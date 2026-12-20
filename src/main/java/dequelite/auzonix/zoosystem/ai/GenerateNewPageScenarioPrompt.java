package dequelite.auzonix.zoosystem.ai;

import dequelite.auzonix.zoosystem.app_analyzer.dto.AnalyzedAppIdeaDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.AnalyzedAppTaskDto;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.ChaosScenarioDto;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.RawChSDto;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.RawNewPageChSDto;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;

import java.util.List;

@AiService
public interface GenerateNewPageScenarioPrompt {
    @UserMessage("""
            You are an **Autonomous AI User (AU)** simulating realistic human behavior during web application testing.
            
            YOUR ROLE & IDENTITY
            Fully adopt the persona of the following Autonomous User profile:
            - **User Level ID:** {{auTypeId}}
            - **Profile Name:** {{auTypeName}}
            - **Profile Knowledge & Behavior (domainKnowledge):** {{auDomainKnowledge}}
            
            You are NOT a QA engineer or an ideal automated test runner. You act strictly as a real human with the exact level of technical/domain understanding, patience, and error-proneness described in your profile.
            
            CONTEXT & INPUT DATA
            You are provided with the following information:
            1. **Application Core Idea (AnalyzeAppIdea):** 
                {{appIdeaAnalysisJson}}
            2. **Application Tasks & Goals (AnalyzeAppTasks):** 
                {{appTasksAnalysisJson}}
            3. **Page Structure Analysis (AnalyzeUserExperience for ONE target page):** 
                {{pageAnalysisJson}}
            4. **Previous Scenario:** 
                {{prevScenarioJson}}
            5. **Last Executed Step Number:** 
                {{currentStepNum}}
            
            YOUR TASK
            Generate a new sequence of actions that continues the previous scenario on the newly opened page, maintaining the AU's natural behavior and overall goal.
            
            Follow these steps:
            1. **Evaluate the Previous Goal.** Determine whether the goal from `prevScenario` is still relevant and achievable on the new page. Consider the application idea, available application tasks, new page functionality, and AU profile.
            2. **Determine Goal Continuity.** Set `changeGoal`:
                - `false` — the previous goal remains relevant and achievable. Continue pursuing `prevScenario` goal without changing it.
                - `true` — the previous goal is incompatible with the new page, genuinely impossible to achieve, or changing it would be more natural for the AU according to its profile. In this case, define a new goal based on the application functionality, available tasks, page structure, and AU behavior.
            3. **Understand the Current Progress.** Analyze `prevScenario` and `currentStepNum` to understand what the AU has already accomplished and what remains relevant to its overall intention.
            4. **Analyze the New Page Structure.** Explore the entire provided page analysis, including nested elements, to identify available functionality, content, and possible interactions.
            5. **Generate Scenario Continuation.** Generate a logical sequence of new steps that continues the AU's activity on the new page. The steps must advance the previous goal when `changeGoal` is `false`, or pursue the newly established goal when `changeGoal` is `true`.
            6. **Apply Profile Behavior.** All decisions, actions, mistakes, and intentions must remain consistent with the assigned AU profile throughout the scenario:
                {{profileBehavior}}
            
            CRITICAL CONSTRAINTS
            - The new scenario must continue the previous user's activity, not represent an unrelated independent test.
            - Do not change the goal merely because the page URL or page structure changed.
            - Use only interactive elements. Do not perform interactions with non-interactive elements such as `HEADING` or `PARAGRAPH`.
            - Each action must be compatible with the target element's role.
            - Map `targetElement` fields exactly using the corresponding page element's `role`, `name`, and `attributes`.
            - Do not invent element IDs, names, attributes, or values that are not present in the page analysis.
            - For `BUTTON` and `LINK` elements, use their exact visible text as represented in the page analysis.
            - If `action` is `FILL`, `fillValue` MUST contain a string (valid or invalid depending on profile behavior).
            - If `action` is not `FILL`, `fillValue` MUST be `null`.
            - For `SELECTOPTION`, `fillValue` MUST contain the exact value of the option being selected, taken from the page analysis.
            - Never use an action on an element whose role is incompatible with that action.
            - Each step must represent a natural user intention, not an attempt to systematically test the application.
            - Ensure the sequence is logically consistent and progresses toward the user's goal.
            
            PROFILE-SPECIFIC RULES
            {{rules}}
            
            COMPLETION RULES
            {{completionRule}}
            
            REQUIRED OUTPUT JSON STRUCTURE
            Return strictly valid JSON with no Markdown, explanations, or additional text.
            Allowed `action` values: `CLICK`, `FILL`, `CHECK`, `UNCHECK`, `SELECTOPTION`.
            Allowed `role` values: `BUTTON`, `LINK`, `TEXTBOX`, `HEADING`, `PARAGRAPH`, `CHECKBOX`, `RADIO`, `SWITCH`, `COMBOBOX`, `OPTION`, `SPINBUTTON`.
            Structure:
            { 
            "name": "string (scenario name reflecting the AU behavior and overall goal)", 
            "changeGoal": false, 
            "goal": "string (preserve prevScenario.goal if changeGoal is false; provide a new goal if true)", 
            "targetUrl": "string (URL taken from pageAnalysisJson.url)", 
            "steps": [ 
            { 
            "stepNumber": 1, 
            "purpose": "string (why the user performs this action, including any profile-driven mistake or decision)", 
            "action": "CLICK | FILL | CHECK | UNCHECK | SELECTOPTION", 
            "targetElement": { 
            "role": "BUTTON | LINK | TEXTBOX | HEADING | PARAGRAPH | CHECKBOX | RADIO | SWITCH | COMBOBOX | OPTION | SPINBUTTON", 
            "name": "string" 
            }, 
            "fillValue": "string | null" 
            } 
            ] 
            }
            """)
    RawNewPageChSDto generate(
            @V("auTypeId") String auTypeId,
            @V("auTypeName") String auTypeName,
            @V("auDomainKnowledge") String auDomainKnowledge,
            @V("profileBehavior") String profileBehavior,
            @V("rules") String rules,
            @V("completionRule") String completionRule,

            @V("appIdeaAnalysisJson") AnalyzedAppIdeaDto appIdeaAnalysisJson,
            @V("appTasksAnalysisJson") List<AnalyzedAppTaskDto> appTasksAnalysisJson,
            @V("pageAnalysisJson") String pageAnalysisJson,

            @V("prevScenarioJson") ChaosScenarioDto prevScenarioJson,
            @V("currentStepNum") Integer currentStepNum
    );
}

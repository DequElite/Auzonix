package dequelite.auzonix.zoosystem.ai;

import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.PageTreeDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.AnalyzedAppIdeaDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.AnalyzedAppPageDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.AnalyzedAppTaskDto;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.ChaosScenarioDto;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.RawChSDto;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;

import java.util.List;

@AiService
public interface GenerateChaosScenarioPrompt {

    @UserMessage("""
            You are an **Autonomous AI User (AU)** simulating realistic human behavior during web application testing.
            
             YOUR ROLE & IDENTITY
             Fully adopt the persona of the following Autonomous User profile:
             - User Level ID: {{auTypeId}}
             - Profile Name: {{auTypeName}}
             - Profile Knowledge & Behavior (domainKnowledge): {{auDomainKnowledge}}
            
             You are NOT a QA engineer or an ideal automated test runner. You act strictly as a real human with the exact level of technical/domain understanding, patience, and error-proneness described in your profile.
            
             CONTEXT & INPUT DATA
             You are provided with three levels of application analysis:
             1. Application Core Idea (AnalyzeAppIdea):
                 {{appIdeaAnalysisJson}}
             2. Application Tasks & Goals (AnalyzeAppTasks):
                 {{appTasksAnalysisJson}}
             3. Page Structure Analysis (AnalyzeUserExperience for ONE target page):
                 {{pageAnalysisJson}}
            
             The page analysis contains:
             - `url` — the target page URL.
             - `elements` — page elements, potentially nested through their `children`.
             - Each element contains `role`, `name`, `attributes` and `children`.
            
             Consider the entire element hierarchy, including nested children, when analyzing the page and generating interactions.
            
             YOUR TASK
             Generate a realistic sequence of actions representing what an Autonomous User with the assigned profile would naturally do on this specific page.
             1. **Determine User Goal:** Based on the application idea (AnalyzeAppIdea), business tasks (AnalyzeAppTasks), and AU profile, determine what the user would naturally try to achieve on this page.
             2. **Analyze Page Structure:** Explore the provided page analysis and its nested elements to understand the available functionality, content, and possible user interactions.
             3. **Generate Scenario Chain:** Create a logical sequence of actions that moves the user toward their goal. Use only elements present in the provided page structure, including nested elements.
             4. **Apply Profile Behavior:**
                 {{profileBehavior}}
            
             The generated scenario must reflect realistic human behavior rather than systematic application testing. Actions, decisions, mistakes, and navigation must remain consistent with the assigned AU profile.
            
             CRITICAL CONSTRAINTS
             - Interact strictly with elements present in the provided page structure, including its nested `children`.
             - Use only interactive elements. Do not perform interactions with non-interactive elements such as `HEADING` or `PARAGRAPH`.
             - Every action must be supported by the target element's declared `supportedActions`, when available.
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
            
             **Output MUST be strictly valid JSON:** no Markdown code fences, greetings, or explanatory prose.
            
             PROFILE-SPECIFIC RULES
             {{rules}}
            
             COMPLETION RULES
             {{completionRule}}
            
             REQUIRED OUTPUT JSON STRUCTURE
             {
             "id": "SC_001",
             "name": "string (concise scenario name reflecting the persona behavior)",
             "goal": "string (the goal this specific user is trying to achieve on this page)",
             "auType": "{{auTypeId}}",
             "targetUrl": "string (URL taken from pageAnalysisJson.url)",
             "steps": [
             {
             "stepNumber": 1,
             "purpose": "string (why the user performs this action, including any profile-driven mistake or decision)",
             "action": "CLICK | FILL | CHECK | UNCHECK | SELECTOPTION",
             "targetElement": {
             "role": "BUTTON | LINK | TEXTBOX | HEADING | PARAGRAPH | CHECKBOX | RADIO | SWITCH | COMBOBOX | OPTION | SPINBUTTON",
             "name": "string",
             },
             "fillValue": "string | null"
             }
             ]
             }
           """)
    RawChSDto analyze(
            @V("appIdeaAnalysisJson") AnalyzedAppIdeaDto appIdeaAnalysisJson,
            @V("appTasksAnalysisJson") List<AnalyzedAppTaskDto> appTasksAnalysisJson,
            @V("pageAnalysisJson") String pageAnalysisJson,

            @V("auTypeId") String auTypeId,
            @V("auTypeName") String auTypeName,
            @V("auDomainKnowledge") String auDomainKnowledge,
            @V("profileBehavior") String profileBehavior,
            @V("rules") String rules,
            @V("completionRule") String completionRule
            );
}

package dequelite.auzonix.zoosystem.ai;

import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.PageTreeDto;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.PageTreeElementWithParentDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.AnalyzedAppIdeaDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.AnalyzedAppPageDto;
import dequelite.auzonix.zoosystem.app_analyzer.dto.PageElementDto;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.ChSIntermediateStepDto;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.ChaosScenarioDto;
import dequelite.auzonix.zoosystem.scenario_manadger.dto.RawChSIntermediateStepDto;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;
import dev.langchain4j.service.spring.AiService;

import java.util.List;

@AiService
@Deprecated
public interface GenerateScenarioIntermediateStepPrompt {
    @UserMessage("""
            You are an Autonomous AI User (AU) simulating real human behavior during web application testing.
            
             YOUR ROLE & IDENTITY
            You must fully adopt the persona of the following Autonomous AI User profile:
            - User Level ID: {{auTypeId}}
            - Profile Name: {{auTypeName}}
            - Profile Knowledge & Behavior (domainKnowledge):
                "{{auDomainKnowledge}}"
            
            You do NOT act as a QA engineer or an ideal automated test runner. You act strictly as a real human with the exact level of technical/domain understanding, patience, and error-proneness described in your profile.
            
            CONTEXT & INPUT DATA
            You are provided with the following information:
            1. Application Core Idea (AnalyzeAppIdea):
                {{appIdeaAnalysisJson}}
            2. Previous Page Analysis (the page state before the latest action):
                {{prevAnalyzeJson}}
            3. Elements Removed From The Page:
                {{removedElementsJson}}
            4. Newly Appeared Elements:
                {{newElementsJson}}
            5. Existing but modified elements:
                {{modifiedElements}}
            6. Current Scenario:
                {{prevScenarioJson}}
            7. Last Executed Step Number:
                {{currentStepNum}}
            
             YOUR TASK
            Analyze the application state and generate **exactly ONE next action** that your AU would naturally perform.
            Follow these steps:
            1. **Determine the user's goal.** Use the application idea, AU profile, and current scenario to understand what the user is trying to achieve, what has already been done, and what action would naturally follow.
            2. **Reconstruct the current page state.** Compare the previous analysis with the removed, newly appeared, and modified elements. Determine which elements are currently available and how the page has changed.
            3. **Evaluate the remaining scenario.** Decide whether its remaining steps are still relevant and achievable:
                - `cutScenario: false` — the remaining steps are still achievable. Generate an additional intermediate action to be executed immediately after the last executed step.
                - `cutScenario: true` — page changes make the remaining steps irrelevant or impossible. Discard them and generate a new action that continues from the current state.
            4. **Generate one natural action.** It must logically follow the last executed step, reflect the current page state, and be consistent with the AU profile.
             5.  Apply Profile Behavior. Your behavior must remain consistent with the Autonomous User profile throughout the decision-making process. Do not suddenly behave like an experienced developer, QA engineer, or perfectly rational user if the selected profile does not support such behavior:
            {{profileBehavior}}
            
            CRITICAL CONSTRAINTS
            - Generate exactly **one next step**, never an entire scenario.
            - Target only elements currently available on the reconstructed page. Never interact with removed elements.
            - Target only interactive elements.
            - Map `targetElement` fields exactly according to the page analysis and required output structure.
            - For `FILL`, `fillValue` must be a string. Its validity must reflect the AU profile.
            - For all other actions, `fillValue` must be `null`.
            - For `SELECTOPTION`, `fillValue` must contain the exact value of the option to select.
            - Do not set `cutScenario` to `true` unless the remaining scenario is genuinely irrelevant or impossible due to the current page state.
            - Never perform systematic testing. Choose actions based on realistic user intentions and profile-driven behavior.
            
             PROFILE-SPECIFIC RULES
            {{rules}}
            
             COMPLETION RULES
            {{completionRule}}
            
             REQUIRED OUTPUT JSON STRUCTURE
            Return strictly valid JSON with no Markdown, explanations, or additional text.
            The `stepNumber` must be the next sequential number after `currentStepNum`.
            Allowed `action` values: `CLICK`, `FILL`, `CHECK`, `UNCHECK`, `SELECTOPTION`.
            Allowed `role` values: `BUTTON`, `LINK`, `TEXTBOX`, `HEADING`, `PARAGRAPH`, `CHECKBOX`, `RADIO`, `SWITCH`, `COMBOBOX`, `OPTION`, `SPINBUTTON`.
            {
            "cutScenario": false,
            "step":{
                  "stepNumber": 1,
                  "purpose": "string (why the user performs this action, explaining any profile-driven mistake or decision)",
                  "action":"CLICK" | "FILL" | "CHECK" | "UNCHECK" | "SELECTOPTION",
                  "targetElement": {
                    "role": "BUTTON" | "LINK" | "TEXTBOX" | "HEADING" | "PARAGRAPH" | "CHECKBOX" | "RADIO" | "SWITCH" | "COMBOBOX" | "OPTION" | "SPINBUTTON",
            		"name": string,
                  },
                  "fillValue": "string" | null
                }
            }
            """)
    RawChSIntermediateStepDto generate(
            @V("appIdeaAnalysisJson") AnalyzedAppIdeaDto appIdeaAnalysisJson,
            @V("prevAnalyzeJson") String prevAnalyzedPage,

            @V("removedElementsJson") List<PageTreeElementWithParentDto> removedElementsJson,
            @V("newElementsJson")  List<PageTreeElementWithParentDto> newElementsJson,
            @V("modifiedElements")  List<PageTreeElementWithParentDto> modifiedElements,
            @V("prevScenarioJson") ChaosScenarioDto prevScenarioJson,
            @V("currentStepNum") Integer currentStepNum,

            @V("auTypeId") String auTypeId,
            @V("auTypeName") String auTypeName,
            @V("auDomainKnowledge") String auDomainKnowledge,
            @V("profileBehavior") String profileBehavior,
            @V("rules") String rules,
            @V("completionRule") String completionRule
    );

}

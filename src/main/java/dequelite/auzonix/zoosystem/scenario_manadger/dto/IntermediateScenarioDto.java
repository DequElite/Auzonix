package dequelite.auzonix.zoosystem.scenario_manadger.dto;

import java.util.List;

public record IntermediateScenarioDto (
        boolean needIntermediateScenario,
        boolean cutScenario,
        List<ChSStepDto> steps
) {
}

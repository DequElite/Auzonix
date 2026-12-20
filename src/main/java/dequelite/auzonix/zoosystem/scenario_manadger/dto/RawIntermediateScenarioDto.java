package dequelite.auzonix.zoosystem.scenario_manadger.dto;

import java.util.List;

public record RawIntermediateScenarioDto(
        boolean needIntermediateScenario,
        boolean cutScenario,
        List<RawChSStepDto> steps
) {
}

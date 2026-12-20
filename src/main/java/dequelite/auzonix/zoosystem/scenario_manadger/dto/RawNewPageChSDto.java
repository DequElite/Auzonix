package dequelite.auzonix.zoosystem.scenario_manadger.dto;

import java.util.List;
import java.util.UUID;

public record RawNewPageChSDto(
        boolean changeGoal,
        String name,
        String goal,
        String targetUrl,
        List<RawChSStepDto> steps
) {

}

package dequelite.auzonix.zoosystem.scenario_manadger.dto;

import java.util.List;

public record NewPageChSDto (
    boolean changeGoal,
    String name,
    String goal,
    String targetUrl,
    List<ChSStepDto> steps
) {}

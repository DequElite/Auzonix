package dequelite.auzonix.zoosystem.text_formatters;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.PageTreeDto;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.PageTreeElementAttributeDto;
import dequelite.auzonix.zoosystem.app_analyzer.browser_analyzers.AccessibilityAnalyzers.dto.PageTreeElementDto;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PageTreeFormatterService {
    private final ObjectMapper objectMapper = new ObjectMapper();

    public String format(PageTreeDto pageTree) {
        ObjectNode root = objectMapper.createObjectNode();

        addString(root, "url", pageTree.getUrl());

        ArrayNode elements = root.putArray("elements");

        if (pageTree.getElements() != null) {
            for (PageTreeElementDto element : pageTree.getElements()) {
                if (element != null) {
                    elements.add(formatElement(element));
                }
            }
        }

        try {
            return objectMapper.writeValueAsString(root);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to format page tree", e);
        }
    }

    private ObjectNode formatElement(PageTreeElementDto element) {
        ObjectNode node = objectMapper.createObjectNode();

        if (element.getRole() != null) {
            node.put("role", element.getRole().name());
        }

        addString(node, "name", element.getName());

        addAttributes(node, element.getAttributes());

        addChildren(node, element.getChildren());

        return node;
    }

    private void addAttributes(
            ObjectNode node,
            List<PageTreeElementAttributeDto> attributes
    ) {
        if (attributes == null || attributes.isEmpty()) {
            return;
        }

        ObjectNode attrs = objectMapper.createObjectNode();

        for (PageTreeElementAttributeDto attribute : attributes) {
            if (attribute == null
                    || isBlank(attribute.getName())
                    || isBlank(attribute.getValue())) {
                continue;
            }

            attrs.put(attribute.getName(), attribute.getValue());
        }

        if (!attrs.isEmpty()) {
            node.set("attributes", attrs);
        }
    }

    private void addChildren(
            ObjectNode node,
            List<PageTreeElementDto> children
    ) {
        if (children == null || children.isEmpty()) {
            return;
        }

        ArrayNode childNodes = objectMapper.createArrayNode();

        for (PageTreeElementDto child : children) {
            if (child != null) {
                childNodes.add(formatElement(child));
            }
        }

        if (!childNodes.isEmpty()) {
            node.set("children", childNodes);
        }
    }

    private void addString(
            ObjectNode node,
            String field,
            String value
    ) {
        if (!isBlank(value)) {
            node.put(field, value);
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}

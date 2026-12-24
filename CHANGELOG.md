# **24.12.2026 - Accessibility tree Refs [0.3-26m12v4.ft]**
This update fixes an issue with element detection: when a page contains multiple elements with the same name and role, the locator finds all of them, causing the system to fail.

To resolve this, the element identification system was redesigned to use `refs`, which allow the system to locate specific elements individually.
# **20.12.2026 - New Scenario Model [0.3-26m12v3.ft]**
## **Improved**
- Separated scenario generation tasks for initial scenarios and newly opened pages.
- Improved intermediate scenario generation: AI can now generate multiple consecutive steps when necessary.
# 14.12.2026 - Auzonix 0.3 Release "Accessibility Roar" [0.3-26m12v2.b]

This release focuses on improving accessibility-based page analysis and element interaction, making Auzonix more reliable when navigating dynamic web applications.

**Key Improvements**
- Accessibility Tree Analysis: Improved processing of browser accessibility trees to better understand page structure, elements, and their relationships.
- Optimized Page Representation: Introduced a compact hierarchical JSON representation that preserves element nesting while removing unnecessary empty fields and reducing token consumption.
- Enhanced Element Location: Improved element identification with a multi-level locator strategy based on accessibility roles, names, and HTML attributes.
- Dynamic Page Understanding: Improved the handling of page changes by comparing previous and current page structures, identifying removed, new, and modified elements.

**Goal of This Release**
Make Artificial Users more aware of application structure and more reliable in their interactions, while keeping AI context compact and efficient.

Auzonix continues to evolve toward realistic, adaptive Artificial User behavior rather than conventional scripted test automation.

# 05.12.2026 - Adaptive Page Navigation and Fixes [0.2-26m11v9.b]

## Improved
* Cleaner, more modular code
* Unified test execution state (reduces the risk of bugs and lost updates)
* The AI can now react to page navigation and generate scenarios based on the pages
* The AI can now explore the entire site

## Fixed
* Fixed a bug with page state comparison
* Fixed many other minor bugs

# 29.11.2026 - Pages comparing algorithm fixes [0.2-26m11v8.ft]

## Fixed
- Page comparison during testing is no longer 100% exact; instead, it compares elements based on specific data.

# 26.11.2026 - AI Optimization Update [0.2-26m11v7.ft]

## Improved
- Reduced AI usage during scenario generation: the AI now returns only the ID of the element it needs to interact with and the actions to perform, while the system automatically fills in the corresponding element data.
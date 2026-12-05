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
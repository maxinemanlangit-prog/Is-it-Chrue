# AI Prompt & Verification Log

**Project:** Is It Chrue?  
**Student:** [Your Name]  
**Course:** ITMSD 1  
**Date:** [Submission Date]

## 1. Key Prompts Used (3-5)

### Prompt 1 - Project/UI Planning
**Tool:** Google AI Studio / Antigravity  
**Prompt:** "Design a Native Android Kotlin Jetpack Compose Material 3 app called 'Is It Chrue?' for Filipino students. It should fact-check scanned posts/images/text using Gemini API. Include 4+ screens: Welcome, Scan, Result, History, Settings. Use CameraX, ML Kit OCR, Room, DataStore, and clear loading/error states."  
**How I used it:** Generated initial screen flow, Compose scaffold ideas, and navigation structure. I reviewed and modified layout, naming, and state handling.

### Prompt 2 - Gemini Fact-Check JSON Contract
**Tool:** Google AI Studio  
**Prompt:** "Create a Gemini generateContent prompt and JSON schema for fact-checking a social media post. Return verdict (LIKELY_TRUE, POTENTIALLY_FAKE, MISLEADING, UNVERIFIED), confidenceLevel, confidenceNote, mainClaim, supportingEvidence, contradictingEvidence, warningSigns, beforeYouShare, recommendedAction. Do not invent sources or URLs. If evidence is insufficient, return UNVERIFIED."  
**How I used it:** Tested in AI Studio, then adapted into `DirectGeminiAnalyzerService` / app prompt. I added stricter rules against hallucinated sources and fake certainty.

### Prompt 3 - Android Error Handling / UX
**Tool:** Antigravity / ChatGPT / Gemini  
**Prompt:** "In Jetpack Compose Android, how should I show loading, API timeout, missing API key, and retry states for a Gemini fact-check request? Keep touch targets >=48dp and clear user messages."  
**How I used it:** Added loading indicators, error cards/messages, retry flow, and API key configuration status in Settings.

### Prompt 4 - API Key Security
**Tool:** Antigravity / Google AI Studio  
**Prompt:** "How do I store a Gemini API key securely for a student Android MVP without hardcoding it in source or committing to GitHub? Use local.properties or in-app Settings stored on-device."  
**How I used it:** Implemented local.properties/.env.example support through Secrets Gradle Plugin and added in-app key storage using DataStore. Confirmed `.gitignore` excludes local.properties/.env.

## 2. Bugs / Issues Caught and Fixed (at least 2)

### Issue 1 - API Key / Configuration Risk
- **Problem:** Early prototype exposed or risked exposing API key configuration; guidelines require no hardcoded/committed secrets.
- **How I caught it:** Reviewed guidelines and checked `.gitignore`, build config, and Settings flow.
- **Fix:** Added `GEMINI_API_KEY` to `.env.example`, ignored `local.properties`/`.env`, used Secrets Gradle Plugin, and added in-app key entry stored on-device via DataStore. Removed any hardcoded key.

### Issue 2 - Unclear/Unsafe AI Output
- **Problem:** AI responses could be unstructured or overly confident, making UI unreliable and risking hallucinated verification.
- **How I caught it:** Tested sample posts in AI Studio and on-device; observed need for strict JSON and honest UNVERIFIED handling.
- **Fix:** Added strict JSON response schema/parsing, verdict rules, confidence estimate note, and guardrails: "do not invent sources/URLs; use UNVERIFIED when evidence is insufficient."

### Issue 3 - Empty/Blurry Scan Handling (if applicable)
- **Problem:** OCR/scanned images can be blurry or contain no readable text.
- **How I caught it:** Tested camera/gallery scans with poor-quality images.
- **Fix:** Added OCR extraction review, validation messages, loading/error states, and user guidance to retake/enter text manually.

## 3. Device Testing Before Submission

- [ ] Installed APK on Android emulator/physical device.
- [ ] App launches with no crash.
- [ ] Welcome/Onboarding navigation works.
- [ ] Scan screen accepts text input and runs Gemini fact-check.
- [ ] Camera/gallery/image scan flow works (if included) and handles permission denied.
- [ ] Loading state visible during Gemini request.
- [ ] Error state shown for missing API key / no internet / timeout; retry works.
- [ ] Result screen shows verdict, confidence estimate, explanation, warnings, and recommended action.
- [ ] Save result persists in History after app restart (Room/DataStore).
- [ ] Settings screen saves API key/language and app behaves correctly.
- [ ] No API key committed in GitHub/repo zip (`local.properties`, `.env` excluded).
- [ ] Tested on Wi-Fi and mobile data (if available).

## 4. Notes on Responsible AI Use

I used AI tools to accelerate scaffolding, prompt drafting, and debugging, but I reviewed, edited, and tested the generated code. I can explain the navigation, Compose UI, ViewModel/state flow, Gemini API request/response handling, and local persistence during the oral defense.

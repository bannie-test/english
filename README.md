# English Coach (personal)

A private Android app for advanced English practice with an AI coach powered by Claude.

## Features
- **Words (flashcards)** – spaced repetition (SM-2) with a starter deck of ~110 C1/C2 words and
  everyday words with overlooked meanings (contronyms, UK/US differences, false friends).
  Pronunciation via text-to-speech. Generate new packs with AI, or add a word and let the AI fill it in.
- **Coach** – ask anything about nuance, word choice and idioms; it can quiz you on your own deck.
- **Writing** – C1–C2 tasks; detailed corrections, CEFR estimate, upgrades and a model rewrite.
- **Reading** – original advanced texts with inference/tone questions; marked answers and vocabulary.
- **Listening** – AI-written scripts read aloud (British/American/Australian/Indian voice, adjustable speed),
  comprehension questions, dictation, hidden transcript.
- **Speaking** – talk through the mic; the coach answers out loud and gives short feedback on what you said.

The coach is an agent with tools that act on your phone's data: it can save words to your deck,
remember your recurring mistakes, and pull your study words into practice.

## Setup
1. Install the latest APK from **Releases**.
2. Open **Settings** → paste your Claude API key (console.anthropic.com → API keys). Stored only on the phone.
3. Default model: Claude Opus 5.5 (switch to Sonnet 5.5 / Haiku 5.5 in Settings to save money).

## Auto update
Every push to the default branch builds a signed APK in GitHub Actions and publishes release `v<run number>`.
The app checks the latest release on start (and from Settings) and offers to download and install it.

**One-time:** add a repository secret named `SIGNING_KEY` (Settings → Secrets and variables → Actions)
containing the base64 of the app's signing key. Without it each build gets a random debug key and
Android will refuse to install it over the previous version.
To make your own key: `keytool -genkeypair -keystore release.p12 -storetype PKCS12 -alias coach -keyalg RSA -keysize 2048 -validity 36500 -storepass englishcoach -keypass englishcoach -dname "CN=English Coach"`
then `base64 -w0 release.p12` and paste the output as the secret.

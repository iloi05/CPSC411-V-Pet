# Project V Pet
Team members:
- Ivy Loi
- Peijun Zhao
## Project description
This project is a virtual pet simulator where the player is required to log in.
The player can choose between taking care of a dog or a cat. To take care of the virtual pet,
the player must feed it, play with it, pet it, and clean it. The game also has a feature where the player can chat
with their pet through an AI chat bot.
## Problem our game solves
Our game solves the problem of boredom, the app allows the user to have something to do.
With our chat feature, the app also helps combat loneliness if the palyer has no one to talk to.
## Main features
- Login
- Picking and Repicking pet
- Data Persistence for keeping track of pet statuses:
  - Happiness
  - Hunger
  - Cleanliness
- Play with pet
- Pet pet
- Feed pet
- Clean pet
## Technologies used
- Android studios
- Gemini AI
- Gemini API
## Architecture overview
1. System Context & Problem Scope:
  - Goal:
    - Aleviate boredom
  - What is out of scope:
    - Walk feature (walking the pet)
    - Transition to a bathroom screen for cleaning the pet
    - Transition to an outdoor screen for playing with the pet
  - External actors & sytems:
    - Users:
      - People who like idle games
      - People who need something digital to occupy themselves while waiting for something
    - Third-party APIs:
      - Google Gemini API
    - External services / hardware that interacts with our system:
      - Google Gemini API
    - Key constraints & quality goals
      - There is a limit to how much you can chat with the virtual pet with the chat feature
2. High-Level Structure & Components
  - Major building blocks:
    - UI built in Kotlin, files include:
      - AuthScreen.kt
      - ChatScreen.kt
      - GameScreen.kt
      - LoadingScreen.kt
      - SettingsScreen.kt
    - Backend built in Kotlin, files include:
      - PetComponents.kt
      - ChatComponents.kt
      - SoundManager.kt
  - Architectural style:
    - Buttons and sprites are displayed through the front end files
    - Functionalities and button behavior are stored in back end files
3. Data & Runtime Flow
  - Navigation flow
    1. AuthScreen, success calls `onAuthSuccess()`
    2. LoadingScreen, Dog or Cat gets picked by user, `onContinue()` gets called after
    3. GameScreen, tapping on settings icon calls `onOpenSettings()`
    4. SettingsScreen:
       - `onBack` returns to GameScreen
       - onRepickPet returns to LoadingScreen
       - onLogout returns to AuthScreen 
  - Data Flow:
    - Log-in:
      - User types in their log-in credentials, then clicks the log in button which calls `viewModel.submit(email, password, isLoginMode)`
      - `submit` returns a `String?`, this yields an error message or `null` on success. On `null` the screen calls `onAuthScuees()`, otherwise it shows the error.
      - `onScreenShown()` is called via `LaunchedEffect` for both music and state setup
    - Loading Screen:
      - User taps a pet to be selected (`PetSelectionCard`). This calls `viewModel.choosePet("dog" | "cat")`, after `onContinue()` is called.
      - Chosen pet is stored in ViewModel and shared with `PetViewModel` for data persistence
    - Game screen:
      - `PetViewModel.state` gives `petType`, `happiness`, `hunger`, `clean`. `isEating`, `isPlaying`, `isCleaning`
      - `PetChatViewModel.petReaction` gives AI speech bubble text
  - Key workflows/interactions:
    1. Onboarding:
       - App is opened to AuthScreen
       - Log In and Sign up is toggled between, credentials are entered, and the button to log in is tapped
       - `viewModel.submit()` validates the information submitted synchronously. On success, `onAuthSuccess()` is run
       - LoadingScreen asks for either a Dog or Cat to be picked
       - `choosePet(type)` saves the choice and navigates to GameScreen
    2. Caring for pet:
       - Play, Pet, Feed, and Clean all:
         - update stats for happiness, hunger, and cleanliness
         - trigger sprite animation through `isPlaying`, `isEating`, or `isCleaning`
         - Sends new state to chat ViewModel generating an AI reaciton bubble
    3. Cleaning with draggable soap:
       - Clean button is tapped, which toggles the soap on/off
       - Dragging soap in the pet's bounding box (`petBoads`) calls `onScrub(distance)` and raises cleanliness meter
       - Soap disappears after cleanliness meter reaches 100
    4. AI pet reactions
       - After petting, playing with, feeding, or cleaning the pet, `reactToAction("Feed", type, happiness, hunger, clean)` is called
       - AI generates short in-charcter line that's published to `petReaction`
       - White card fades to near top of screen
       - Bubble auto-dismisses after 5 seconds
       - User can drag bubble anywhere while visible
    5. Free-form chat with pet
       - Chat icon tapped opens ChatDialog
       - User message is typed and `sendMessage(text, petType, happiness, hunger, clean)` is called
       - User message shows up on right side of chat screen, "Your pet is thinking..." shows while `is loading is true`
       - AI replay shows up on left side of chat screen
    6. Settings
       - Dragging volume bar snapps to 10 segments and updates the volume of the background music live
       - Repick Your Pet button shows confirmation dialog asking the user if they're sure they want to reselect their pet. Tapping on the yes button takes them back to the pet selection screen
       - Log Out button shows confimation dialog asking the user if they want to log out, tapping yes takes them back to the log in screen
       - Back button returns the user to the game
    7. Background behavior
      - Music starts when GameScreen is first shown and is adjusted by the volume setting
      - Pet stats can change on their own, happiness, hunger, and cleanliness meters will decay as time passes
4. Deployment, Reliability & Observability
  - Deployment & environments:
    - Compoese screens run on the Main/UI thread
    - ViewModels run in-process, scoped by `viewModel()`
    - Sprites, backgrounds, buttons are bundles in the APK
    - `SoundManager` is run in-precess singleton
    - Soap-scrub collision logic runs on the main thread
    - Auth validation uses uses Android’s built-in local storage API: SharedPreferences.
So when a user signs up, their email and password are saved directly on the device in a private XML file named "user_prefs" via SharedPreferences. When logging in, the app reads the stored email and password from the device's SharedPreferences and checks if they match the user's input.
5. Key Decisions, Trade-offs & Risks
  - Google's Gemini API was used as it provides the official Google AI SDK for Android (com.google.ai.client.generativeai), designed natively for Kotlin. It also works seamlessly with Kotlin Coroutines and Flows (sendMessageStream), making real-time streaming responses in Jetpack Compose UI simple and efficient, and it natively supports systemInstruction, which allows us to inject dynamic pet state into every request.
## Screenshots of all major screens
- Log in Screen:
<img width="462" height="895" alt="Screenshot 2026-12-03 203300" src="https://github.com/user-attachments/assets/fa7067b8-2895-446c-bed6-af6eccc6add6" />

- Game Screen:
<img width="238" height="504" alt="Screenshot 2026-12-03 201747" src="https://github.com/user-attachments/assets/12577cc8-52f7-47ec-a5e4-d99c24c2d57d" />

<img width="471" height="884" alt="Screenshot 2026-12-03 203248" src="https://github.com/user-attachments/assets/8a59bfc9-c047-45f6-9eac-769e2f074eb8" />

- Pick Pet / Loading Screen:
<img width="448" height="879" alt="Screenshot 2026-12-03 164441" src="https://github.com/user-attachments/assets/8b94e6a1-5977-4b95-a43d-73c8450335d5" />

## Installation/run instructions
1. Install Android studios
2. Clone the repository into Android studios
3. Go to [https://aistudio.google.com/api-keys](https://aistudio.google.com/api-keys ) and create an API key
4. Paste that API key into the local.properties file
5. Install the emulator "Pixel 10 Pro XL"
6. Run the app on the emulator
7. When the app starts up, you will be prompted to log in, you need to create an account and log into the app.
## Team Member Contributions
- Ivy Loi:
  - Created Backgrounds for loading screen, and home screen
  - Found and implemented cat and dog sprites
  - Created and implemented button sprites
  - Implemented pet sprite animations
  - Implemented pet cleaning feature
  - Implemented pet feeding feature
  - Implemented pet petting feature
  - Implemented pet playing feature
  - Implemented music audio for game
  - Implemented music management feature for game
- Peijun Zhao:
  - Set up three main screens
  - Implemented pet picking/repicking feature
  - Implemented log-in/log-out feature
  - Implemented API feature
  - Implemented AI chat feature
  - Implemented pet dragging feature
  - Implemented screen changes when certain buttons are pressed

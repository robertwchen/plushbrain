# Demo script

A tight, repeatable demo for showing PlushBrain to a friend, a recruiter, or a
camera. Total time: ~3 minutes. Works **entirely offline** on the stub engine —
no model download required.

## Before you start (1 min)

- [ ] App installed and launched (see [setup-android.md](setup-android.md)).
- [ ] Media volume up; a TTS voice installed.
- [ ] Phone in **airplane mode** — proves it's fully offline. 🔌
- [ ] (Optional) ESP32 powered and paired for glowing eyes.
- [ ] (Optional) Phone tucked into the plush.

## The 30-second hook

> "This is Mochi. It's a stuffed seal with a brain — an old Android phone running
> a local AI, no internet, no cloud, no account. Watch."

Tap the face, type **"hi Mochi!"**, and let it reply + speak. The face goes
`LISTENING → THINKING → TALKING → IDLE` and Mochi talks back in character.

## Suggested beats

1. **It's alive** — say hi, get a warm reply. Point out the state changes on the
   face (sleepy → alert → thinking → happy).
2. **It has a personality** — ask *"are you a robot?"*. Mochi deflects in
   character (never breaks the fourth wall — that's the system prompt at work).
3. **It's offline** — show airplane mode is on. "All of this is running on the
   phone itself."
4. **It's configurable** — long-press the face to open the **Admin screen**.
   Change the **name** to your friend's pet, or tweak the **personality prompt**,
   save, and show the new behavior.
5. **It's embodied** (if ESP32 connected) — the eyes blink while thinking and
   light up happy while talking; the mouth moves with speech.
6. **It's real** — open the repo: clean architecture, ESP32 firmware, swappable
   `LlmEngine`. "Swap the stub for a 1B Llama GGUF and it's a real local LLM."

## Lines that land

- "No Raspberry Pi, no cloud — it's a phone you already own, inside a toy."
- "The personality is just a system prompt. Yours could be a dragon, a grandpa,
  a tutor."
- "Everything you're seeing runs with the network off."

## If something goes wrong

- **No sound?** Check media volume + TTS engine (see
  [troubleshooting.md](troubleshooting.md#no-sound--tts-silent)).
- **No reply?** Make sure you submitted the text; the stub always answers.
- **Eyes dark?** That's fine — the on-screen face is the primary demo; ESP32 is
  a bonus.

## Sample exchange (stub engine)

```
You:   hi Mochi!
Mochi: Oh, hello there! *happy flipper wiggle* I'm so glad you're here.

You:   are you a robot?
Mochi: I'm just a soft little seal who likes you a lot. Want to hear something silly?

You:   tell me a joke
Mochi: Why don't seals share secrets on the ice? Because they might crack up!
```

> The stub engine ships these warm, in-character canned replies so the loop is
> demoable today. Swap in a GGUF model (see
> [setup-models.md](setup-models.md)) for open-ended conversation.

## Recording tip

Film in portrait, get the face filling the frame, and capture the moment the
face transitions to **TALKING** as the audio starts — that sync sells it. Use
this as your README demo GIF (there's a placeholder waiting for it).

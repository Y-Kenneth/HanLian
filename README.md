# 汉练 HanLian

HanLian is an Android app for learning Chinese with the words and the test format of HSK 3.0, levels 1 to 6. It has two pages: a **dictionary** and **workbooks** (练习).

<p>
  <img src="docs/screenshots/dictionary.png" width="23%" alt="Dictionary with the words from A to Z">
  <img src="docs/screenshots/word.png" width="23%" alt="A word with its pinyin, tones and strokes">
  <img src="docs/screenshots/writing.png" width="23%" alt="Writing a character with stroke check">
  <img src="docs/screenshots/workbook.png" width="23%" alt="Cover of a workbook">
</p>
<p>
  <img src="docs/screenshots/listening.png" width="23%" alt="A listening question">
  <img src="docs/screenshots/reading.png" width="23%" alt="A reading question">
  <img src="docs/screenshots/sheet.png" width="23%" alt="The answer sheet">
  <img src="docs/screenshots/result.png" width="23%" alt="The score of a workbook">
</p>

## What it does

**Dictionary**

- 5,400 words of HSK 1 to 6 with pinyin, meaning, sound and tone curves
- Search by hanzi, pinyin or English
- Shows how a word is written, stroke by stroke
- Checks the order and the direction of every stroke that you write with your finger
- Keeps your saved words

**Workbooks**

- 24 workbooks with 1,576 questions, four for every level: listening, reading and writing
- The number of questions and the time follow the real test of each level
- A player for the listening part that can pause, go back and be dragged
- An answer sheet, a score and the right answers after the check
- Texts that cannot be scored are shown next to good answers

All workbooks and sounds are inside the app, so it also works without internet.

## How it is built

The app is written in Java with XML layouts and Material 3.

| Topic | Where to look |
|---|---|
| Data storage | `data/`: SQLite for words, saved words and answers, `SharedPreferences` for the last choices, files for the workbooks |
| Dynamic interfaces | `ui/`: fragments for every form of question, `RecyclerView` with different rows, `view/`: custom views for strokes, writing, tones and the sound |
| Networking | `net/`: OkHttp loads the word lists on the first start, a copy inside the app is used without a connection |
| Multithreading | `net/LevelLoader` loads six levels at the same time, all database and file work runs in threads and returns with `runOnUiThread` or a `Handler` |

```
app/src/main/
├── java/com/example/hanlian/
│   ├── data/     database, files, settings
│   ├── logic/    answers, score, strokes, search
│   ├── media/    sound of the words
│   ├── model/    data classes
│   ├── net/      downloads
│   ├── ui/       activities, fragments, adapters
│   └── view/     custom views
└── assets/
    ├── audio/    one sound for every word
    ├── books/    list of the workbooks and one zip file for each
    ├── strokes/  one file for every character
    └── words/    word lists of the six levels
```

## Run it

You need a current version of Android Studio and a phone or emulator with Android 11 (API 30) or newer.

1. Clone the repository and open the folder in Android Studio.
2. Wait for the Gradle sync and press **Run**.

Or on the command line:

```
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

## Workbooks

The workbooks are in `app/src/main/assets/books/`: the list `books.json` and one zip file with the questions and sounds of each workbook. The app unpacks a workbook when it is opened for the first time. A changed workbook needs a higher `version` and a new file name, for example `h1b2v3.zip` for HSK 1, workbook 2, version 3.

## Sources

| Part | Source | Licence |
|---|---|---|
| Word list | HSK syllabus, November 2025 (CLEC / Chinese Testing International), transcribed by hsk-tutor.com, loaded from [hsk-3.0-vocabulary-dataset](https://github.com/uranbekanarbaev/hsk-3.0-vocabulary-dataset) | see its LICENSE.md |
| Meanings | [Tiagodfs/hsk-3.0-dataset](https://huggingface.co/datasets/Tiagodfs/hsk-3.0-dataset), edited | CC0 |
| | [complete-hsk-vocabulary](https://github.com/drkameleon/complete-hsk-vocabulary), edited | MIT |
| Sound of the words | [audio-cmn](https://github.com/hugolpz/audio-cmn) by Chen Wang, Yue Tan, Nicolas Vion and Hugo Pierre Lopez | CC BY-SA 4.0 |
| | [Lingua Libre](https://lingualibre.org) recordings by Luilui6666 | CC BY-SA 4.0 |
| | Lingua Libre recordings by CanonNi | CC0 |
| Strokes | [Hanzi Writer data](https://github.com/chanind/hanzi-writer-data), from [Make Me a Hanzi](https://github.com/skishore/makemeahanzi) | [Arphic Public License](https://github.com/chanind/hanzi-writer-data/blob/master/ARPHICPL.TXT) |
| Font | [Elms Sans](https://github.com/mara-aa/elms-sans) | [SIL Open Font License](app/src/main/assets/licenses/elms_sans_ofl.txt) |
| Icons | [Material Symbols](https://github.com/google/material-design-icons) | Apache License 2.0 |

The questions of the workbooks were written for this app in the format of the HSK. They are not questions of a real test. The voices of the workbooks and of 924 words are computer voices of the Android speech engine of Google.

HanLian is a student project and is not connected with the HSK organisers.

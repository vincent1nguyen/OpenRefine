# Translate Column: PowerShell startup guide

OpenRefine's **Edit column → Translate column** feature requires a local LibreTranslate server.

## First-time setup

Install Python 3.11 for Windows if it is not already installed. Then run these commands in PowerShell to create a separate environment and install LibreTranslate:

```powershell
py -3.11 -m venv "$env:USERPROFILE\libretranslate-env"
& "$env:USERPROFILE\libretranslate-env\Scripts\python.exe" -m pip install --upgrade pip
& "$env:USERPROFILE\libretranslate-env\Scripts\python.exe" -m pip install libretranslate
```

Start the server with English and Spanish models:

```powershell
& "$env:USERPROFILE\libretranslate-env\Scripts\libretranslate.exe" --load-only en,es
```

Wait for the initial model downloads and startup to finish. Keep this terminal open. The default server address is `http://127.0.0.1:5000`.

`--load-only en,es` limits automatic model installation to English and Spanish when installation runs. It does not remove or hide previously installed models. To request other languages during initial setup, change the comma-separated language codes.

In a **second PowerShell window**, confirm the server's available languages:

```powershell
Invoke-RestMethod http://127.0.0.1:5000/languages | ConvertTo-Json -Depth 5
```

From the OpenRefine repository root, start OpenRefine:

```powershell
.\refine.bat
```

Open `http://127.0.0.1:3333`, open a project, and choose **Edit column → Translate column** from a column's dropdown. Select source and target languages, enter a new column name, review the preview, and click **OK**. If the dialog was open before LibreTranslate started, reopen it or click **Retry**.

These instructions assume OpenRefine itself is already built and working. No changes to `refine.ini` are needed for LibreTranslate's default address.

## Daily startup after setup

Start LibreTranslate in PowerShell:

```powershell
& "$env:USERPROFILE\libretranslate-env\Scripts\libretranslate.exe"
```

Installed language models are reused. You do not need to reinstall LibreTranslate or activate the Python environment. Keep this window open while translating.

In a second PowerShell window, run this from the OpenRefine repository root:

```powershell
.\refine.bat
```

Open `http://127.0.0.1:3333` and use **Edit column → Translate column**. Both programs must be running; OpenRefine does not start LibreTranslate automatically.

To stop LibreTranslate, press **Ctrl+C** in its terminal. Start both programs again after restarting your computer.

## Troubleshooting

- **Python 3.11 is missing:** install it, reopen PowerShell, and retry `py -3.11`.
- **LibreTranslate installation fails:** save the full pip error. Native Windows dependency compatibility can vary; WSL is an alternative without Docker.
- **Server unavailable:** wait for LibreTranslate startup to finish and check the `/languages` URL above.
- **Unexpected languages appear:** the dialog uses the running server's language list, which can include models installed during previous sessions.
- **Port 5000 is already in use:** check whether LibreTranslate is already running in another terminal before starting another copy.

Reference: [LibreTranslate installation documentation](https://docs.libretranslate.com/guides/installation/).

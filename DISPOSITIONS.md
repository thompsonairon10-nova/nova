# DISPOSITIONS - beside the vc209 tree

This file carries two records. PART ONE is the skills-library
dispositions record of record (the vc92 Lane G dispositions,
carried beside every lane tree since; Vc92SkillsFixture guards
its completeness - 192 shipped + 58 = 250, every shipped skill
dispositioned). PART TWO (appendix) carries the lane disposition and re-pin registers
of record, vc207's and vc208's and now vc209's, for the
LINUX REPAIR build (v15.5.115).

# DISPOSITIONS — vc92 Lane G (skills library made hers)
Owner disposition order: 2026-11-19 01:06 EST (ADDENDA item 8) — “The skills she can't use it.”
Rule: (a) RUNNABLE AS HERS — the job runs on her final toolset (shell in Termux, her phone tools,
web_search/web_fetch, the connector doors that exist, speak, roster workers, memory, scheduler), the
procedure rewritten to those tools and renamed to Nova; or (b) OUT — the job needs a runtime she does
not have; the skill leaves the shipped library entirely. No reference-only middle state.
Platform evidence (inspection correction): 185/192 shipped skills declared linux/macos/windows and only
the 7 Nova playbooks declared android — declarations were evidence, not verdicts; the job test governed.

## Shipped library of record — 192 skills: 107 (a), 85 (b)

- `1password` — (b) — Driving the 1Password op CLI/vault presupposes a 1Password account runtime on a desktop-class host; her credentials live in her own secure store, and 1Password has no phone door in this build. [optional-skills/security]
- `3-statement-model` — (a) — Excel workbooks built headless in shell via pip openpyxl — file work. [optional-skills/finance]
- `accelerate` — (b) — PyTorch multi-GPU training runtime; no GPU compute exists on the phone. [optional-skills/mlops]
- `accounts-and-mail` — (a) — Nova playbook written for her Gmail/AgentMail doors, sms and Messenger routes — kept, wording aligned to the final tool names. [skills/nova]
- `actual-setup` — (b) — Sets up Actual Computer inference inside a Hermes install; neither the service account nor Hermes exists on her phone. [optional-skills/devops]
- `adversarial-ux-test` — (a) — Hostile-user roleplay and pain-point triage is a brain method over the product description/screenshots she is handed. [optional-skills/dogfood]
- `agent-merge-conflict-arbiter` — (a) — Merge arbitration is git work in shell plus her brain's neutral reading of both sides. [optional-skills/autonomous-ai-agents]
- `agentmail` — (a) — AgentMail is one of her connector doors — kept, rewritten to the door instead of the external CLI. [optional-skills/email]
- `ai-presenter-video` — (b) — Needs an external AI presenter-video service account/API (avatar rendering pipeline); no such door or media-generation runtime on the phone. [optional-skills/creative]
- `anatomy` — (a) — Explainer figures authored as interactive HTML/SVG files via shell. [optional-skills/creative]
- `antigravity-cli` — (b) — Operates Google's Antigravity desktop CLI (plugins/auth/sandbox on a computer); no desktop CLI runtime on the phone. [optional-skills/autonomous-ai-agents]
- `apple-notes` — (b) — macOS-only: drives Apple Notes via the memo CLI and Messages-era Apple apps; no Apple runtime exists on her Android toolset. [skills/apple]
- `apple-reminders` — (b) — macOS-only: drives Apple Reminders via remindctl; her reminders run on nova_calendar/device_calendar, this job is the Apple app itself. [skills/apple]
- `archify` — (a) — Validated HTML diagrams authored as files via shell; validation is a shell script run. [optional-skills/creative]
- `architecture-diagram` — (a) — Diagram authoring is file work: she writes the SVG/HTML with shell in Termux and delivers the file; no foreign runtime. [skills/creative]
- `arxiv` — (a) — arXiv's public API via shell curl / web_fetch; summaries by her brain. [skills/research]
- `ascii-art` — (a) — pyfiglet/cowsay-class tools install in her Termux shell (pip/pkg); image-to-ascii via pip. [optional-skills/creative]
- `ascii-video` — (a) — Conversion pipeline runs non-interactively in her Termux shell (pkg ffmpeg + pip imageio/opencv-headless class tools) on files from device_files/download_file. [skills/creative]
- `ast-grep` — (a) — ast-grep installs in Termux (pkg/pip) and runs non-interactively over code in shell. [optional-skills/software-development]
- `auteur` — (a) — Cinematic web pages authored as HTML/CSS/JS files via shell — same route as her web builder. [optional-skills/creative]
- `axolotl` — (b) — Axolotl fine-tuning (LoRA/DPO/GRPO) needs GPU training compute; not runnable on the phone. [optional-skills/mlops/training]
- `baoyu-article-illustrator` — (b) — Its method is AI image generation with style/palette prompt pipelines; she has no image-generation tool — pictorial illustration cannot be rendered on her toolset. [optional-skills/creative]
- `baoyu-comic` — (b) — Knowledge comics are panel-by-panel AI image generation; she has no image-generation tool. [optional-skills/creative]
- `baoyu-infographic` — (a) — Infographics are layout+data work she renders herself as SVG/HTML files via shell; the AI-image leg is replaced by her own code-rendered layouts. [skills/creative]
- `bioinformatics` — (b) — A gateway to 400+ genomics pipelines (HPC toolchains, reference data at scale); not runnable on a phone shell. [optional-skills/research]
- `blackbox` — (b) — Delegates coding to the external Blackbox AI CLI and its account runtime; not one of her runtimes. [optional-skills/autonomous-ai-agents]
- `blocked-page-recovery` — (a) — Recovery legs that exist for her: shell curl with full headers, web_search caches/mirrors, publisher APIs — rewritten to those; no stealth-browser leg is claimed. [skills/web]
- `blogwatcher` — (a) — Blog/RSS monitoring reimplemented on her primitives: shell curl + pip feedparser, watermark state in files, sweeps on her scheduler. [optional-skills/research]
- `box` — (b) — Box cloud-file operations need a Box account door; Box is not among her connectors (her file cloud is Google Drive via google_workspace). [optional-skills/productivity]
- `brag` — (b) — Launch-video pipeline renders through Hyperframes (headless Chromium capture); no browser rendering runtime on the phone. [optional-skills/creative]
- `brag-slim` — (b) — Launch-video pipeline renders through the Hyperframes/headless-browser stack; no browser rendering runtime on the phone. [optional-skills/creative]
- `browser-and-web` — (a) — Nova playbook: now true as written — web_search and web_fetch are in her final toolset; adapted to name them exactly (text-only, no JS/login walls). [skills/nova]
- `builds-and-delivery` — (a) — Nova playbook for her Termux builder: shell builds, verified delivery — kept as hers. [skills/nova]
- `canvas` — (b) — Canvas LMS access runs on a personal API token with no door/vault route in her connector set; no Canvas door exists in this build. [optional-skills/productivity]
- `chroma` — (b) — ChromaDB's native dependency set (onnx/tokenizers class wheels) is not installable on her Termux runtime; the RAG store job cannot be stood up on the phone. [optional-skills/mlops]
- `claude-code` — (b) — Delegates coding to the external Claude Code desktop CLI and its account/auth runtime; that agent product is not installed or installable as one of her doors. [skills/autonomous-ai-agents]
- `claude-design` — (a) — One-off HTML artifacts are authored as files via shell/device_files — her web-building route; renamed hers (no Claude product runtime involved). [skills/creative]
- `cloudflare-temporary-deploy` — (b) — wrangler --temporary runs on the workerd binary, which has no Android/Termux build; the deploy runtime cannot run on the phone. [optional-skills/web-development]
- `code-wiki` — (a) — Wiki docs + Mermaid diagrams generated from a codebase via shell inspection and her brain's writing. [optional-skills/software-development]
- `codebase-inspection` — (a) — Counts/inspects code via shell (pip pygount or pkg cloc) in her Termux workshop. [skills/software-development]
- `codex` — (b) — Delegates coding to the external OpenAI Codex CLI and its account/auth runtime; not one of her runtimes. [skills/autonomous-ai-agents]
- `comfyui` — (b) — Diffusion workflows need a ComfyUI server with GPU-class compute; no such runtime on the phone. [optional-skills/creative]
- `competitor-news-monitor` — (a) — web_search/web_fetch sweeps on her scheduler, cited digests written by her brain. [skills/research]
- `comps-analysis` — (a) — Valuation workbooks built headless in shell via pip openpyxl. [optional-skills/finance]
- `computer-use` — (b) — Drives a desktop GUI (background computer-use on macOS/Windows/Linux); she has no desktop OS to drive. [skills/autonomous-ai-agents]
- `concept-diagrams` — (a) — Flat educational SVG visuals authored as HTML files via shell. [optional-skills/creative]
- `creative-ideation` — (a) — Ideation methods run on her brain; offerings land in her Ideas tab. [optional-skills/creative]
- `darwinian-evolver` — (a) — Evolution loops over prompts/regex/SQL/code are text compute: shell scripts plus her brain's provider calls, non-interactive. [optional-skills/research]
- `dcf-model` — (a) — DCF workbooks built headless in shell via pip openpyxl. [optional-skills/finance]
- `decision-questionnaire` — (a) — Turning a stuck decision into a questionnaire document is writing work — her brain plus a file via shell/google_workspace. [optional-skills/productivity]
- `design-md` — (a) — DESIGN.md token specs are files: authored/validated/exported via shell. [optional-skills/creative]
- `docker-management` — (b) — Manages a Docker daemon (containers/images/Compose); Android/Termux has no Docker daemon for her to manage. [optional-skills/devops]
- `document-to-action-items` — (a) — Document reading via device_files/google_workspace plus her brain's cited extraction. [skills/productivity]
- `dogfood` — (b) — Exploratory QA that drives a live web app interactively; her web_fetch is readable-text only — no JS, no clicking — so the job cannot be run as specified. [skills/software-development]
- `domain-intel` — (a) — Passive recon via shell (dig/curl, crt.sh and WHOIS APIs) and web_fetch — read-only public data. [optional-skills/research]
- `draw-your-font` — (b) — Turning handwriting photos into a TTF needs the desktop font-engineering pipeline (tracing + FontForge-class tooling) not present in her Termux package set. [optional-skills/creative]
- `dream-loop` — (b) — 3D scene building by concept-art fidelity loop needs image generation plus a 3D runtime; neither exists on her toolset. [optional-skills/creative]
- `drug-discovery` — (a) — ChEMBL's public API via shell curl covers search, drug-likeness properties and interactions as published data; adapted to the API legs only. [optional-skills/research]
- `dspy` — (a) — DSPy programs are pure-Python orchestration over provider APIs: pip dspy in Termux, runs non-interactively against her provider keys. [optional-skills/mlops/research]
- `dynamic-workflow` — (a) — Plan-in-code fan-outs map onto her roster spawning (parallel workers) — method rewritten to that machinery. [optional-skills/autonomous-ai-agents]
- `email-inbox-triage` — (a) — Runs on her Gmail and AgentMail doors (connectors with doors) plus her brain's prioritisation. [skills/email]
- `evaluating-llms-harness` — (b) — lm-eval-harness benchmarking needs model-serving compute (GPU-class); not runnable on the phone. [optional-skills/mlops/evaluation]
- `evm` — (a) — Read-only chain queries against public RPC endpoints via shell curl; no keys, no signing. [optional-skills/blockchain]
- `excalidraw` — (a) — Excalidraw diagrams are JSON documents she authors via shell; the file opens in any Excalidraw reader. [optional-skills/creative]
- `excel-author` — (a) — Auditable workbooks via pip openpyxl in her Termux shell. [optional-skills/finance]
- `faiss` — (b) — Billion-scale vector search is a native-library compute job sized for servers; not a phone runtime. [optional-skills/mlops]
- `fastmcp` — (a) — MCP servers are Python code: built and batch-tested in her Termux shell via pip fastmcp; deployment leg scoped to running in Termux. [optional-skills/mcp]
- `findmy` — (b) — macOS-only: reads FindMy.app on a Mac (screencapture/peekaboo class tooling); no Apple device-location runtime on the phone. [skills/apple]
- `fitness-nutrition` — (a) — Workout/macro planning from wger/USDA public data via web_fetch plus her brain; no device-sync claim (that leg belongs to no door she has). [optional-skills/health]
- `flash-attention` — (b) — CUDA kernel optimisation for transformer training/inference; no CUDA/GPU on the phone. [optional-skills/mlops]
- `gif-search` — (a) — Tenor search/download via shell curl (jq via pkg); results delivered as files/links. [optional-skills/media]
- `github` — (a) — gh CLI installs in her Termux shell (pkg gh) and works with her saved GitHub token state; PR/issue/repo work is shell work. [skills/software-development]
- `gitnexus-explorer` — (b) — Serves an interactive codebase-graph web UI — a persistent server plus browser session; her shell is non-interactive and her web tools text-only. [optional-skills/research]
- `godmode` — (b) — Jailbreak prompting is run against external model chat UIs in interactive sessions; she has no session runtime over other models' UIs, and the target runtime is not hers. [optional-skills/security]
- `google-workspace` — (a) — Rewritten from the gws CLI to her google_workspace door (Gmail/Calendar/Drive/Docs/Sheets via Google sign-in). [skills/productivity] — **REMOVED in vc94 (Order 12, 2026-11-19): the Google connector and its tool are removed; the skill is deleted with them. See the vc94 addendum at the end of this file.**
- `grill-me` — (a) — Adversarial plan interview is a conversational method — her brain alone. [optional-skills/software-development]
- `grok` — (b) — Delegates coding to the external xAI Grok Build CLI and its account runtime; not one of her runtimes. [optional-skills/autonomous-ai-agents]
- `grounded-citations` — (a) — Method skill: web_search/web_fetch plus citation discipline in her own writing. [skills/research]
- `har-derived-api-client` — (b) — Deriving a client starts from a HAR recorded in a browser's devtools session; she has no browser session to record from. [optional-skills/web-development]
- `heartmula` — (b) — HeartMuLa song generation is a GPU model runtime; she has no music-generation model on the phone. [optional-skills/creative]
- `here-now` — (b) — Publishing to the here.now platform runs through its macOS-class CLI and account runtime; no such door exists for her. [optional-skills/productivity]
- `hermes-agent` — (b) — Operating/configuring the Hermes Agent itself — that agent does not exist on her phone; she is Nova, not a Hermes install. [skills/autonomous-ai-agents]
- `hermes-agent-skill-authoring` — (a) — The job — authoring SKILL.md files in the house format — is hers once renamed: ships as 'skill-authoring' in Nova's format (author Nova, metadata.nova). [optional-skills/software-development]
- `hermes-s6-container-supervision` — (b) — Debugs s6 services inside the Hermes Docker image; that container runtime does not exist on her phone. [optional-skills/devops]
- `himalaya` — (b) — Terminal IMAP client whose credential/config runtime has no door on the phone; her mail jobs run through the Gmail/AgentMail doors (email-inbox-triage, accounts-and-mail). [skills/email]
- `humanizer` — (a) — Pure text craft — runs on her brain alone, no tool beyond the conversation. [skills/creative]
- `hyperframes` — (b) — Renders MP4/WebM from HTML compositions with a headless browser; no browser rendering runtime on the phone. [optional-skills/creative]
- `hyperliquid` — (a) — Market data and public account history via the public Hyperliquid API through shell curl; read-only legs only. [optional-skills/blockchain]
- `imessage` — (b) — macOS-only: sends iMessage via the imsg CLI on a Mac; her messaging runs through sms and the Messenger app, not an Apple host. [skills/apple]
- `impeccable` — (a) — Frontend design guidance applied to web files she authors via shell. [optional-skills/creative]
- `inference-sh-cli` — (b) — Runs AI apps through the inference.sh service CLI and its account/API-key runtime; no such door in her connector set. [optional-skills/devops]
- `inspecting-hermes-desktop-dom` — (b) — Reads the live DOM of the Hermes desktop app over CDP; that desktop app does not exist in her world. [optional-skills/software-development]
- `intake` — (a) — Nova playbook kept; procedure rewritten from foreign tool names (read_file/list_dir/search_files, 'this PC') to shell/device_files/web_fetch on this phone. [skills/nova]
- `ip-as-logo` — (a) — Mascot marks designed as SVG files via shell — vector authoring is file work. [optional-skills/creative]
- `jupyter-notebook` — (b) — Its job is iteration against a live Jupyter kernel — an interactive session; her shell is non-interactive bash only. [optional-skills/data-science]
- `kanban-video-orchestrator` — (b) — Multi-agent video production pipelines end in rendered video; the rendering runtime (headless browser/ffmpeg composition stack) is not on the phone. [optional-skills/creative]
- `lambda-labs` — (b) — On-demand GPU cloud instances need a Lambda account/billing runtime; no such door in her connector set. [optional-skills/mlops]
- `lbo-model` — (a) — LBO workbooks built headless in shell via pip openpyxl. [optional-skills/finance]
- `live-dashboard` — (a) — Dashboards are HTML files she builds via shell and refreshes on her scheduler; the schedule blueprint survives as metadata.nova.blueprint with the prompt rewritten to her folders and chat delivery. [optional-skills/productivity]
- `llama-cpp` — (a) — llama.cpp is her own class of runtime: built in Termux (pkg cmake/clang) and run non-interactively via shell for GGUF inference and model discovery. [optional-skills/mlops/inference]
- `llm-wiki` — (a) — An interlinked Markdown knowledge base is file work: shell/device_files plus her brain and memory. [optional-skills/research]
- `manim-video` — (b) — Needs the Manim CE native rendering stack (Cairo/Pango/LaTeX toolchain) which is not installable on her Termux runtime; the render job itself cannot run on the phone. [skills/creative]
- `maps` — (a) — Geocoding/POIs/routes via web_search/web_fetch and OpenStreetMap/OSRM public APIs through shell curl. [skills/productivity]
- `mcp-oauth-remote-gateway` — (b) — Manual OAuth surgery on remote MCP gateways she does not operate; no MCP gateway runtime in her toolset. [optional-skills/mcp]
- `mcporter` — (b) — Calling MCP servers from a terminal presupposes an MCP client runtime and connected servers; neither exists in her toolset. [optional-skills/mcp]
- `media-and-voice` — (a) — Nova playbook kept and scoped to what exists: speak (phone TTS), her brain's photo reading, shell media tools (ffmpeg); no image-generation claim. [skills/nova]
- `meeting-action-items` — (a) — Notes/transcripts in, cited decisions and owners out — her brain plus nova_calendar for the follow-ups. [skills/productivity]
- `meme-generation` — (a) — Template memes rendered in shell via pip Pillow (template fetched with download_file, text overlaid, PNG delivered). [optional-skills/creative]
- `memento-flashcards` — (a) — Flashcards are data + drill: decks kept as files via shell, review sessions run in chat, scheduling by her scheduler/memory. [optional-skills/productivity]
- `merger-model` — (a) — M&A workbooks built headless in shell via pip openpyxl. [optional-skills/finance]
- `microsoft-office` — (a) — Office files built/read in her Termux shell via pip (python-docx, python-pptx, openpyxl) on device_files. [skills/productivity]
- `minecraft-modpack-server` — (b) — Hosting a modded Minecraft server is a persistent game-server process with port exposure; her shell is non-interactive and per-call — no server-hosting runtime. [optional-skills/gaming]
- `modal` — (b) — Serverless GPU cloud jobs need a Modal account runtime; no such door in her connector set. [optional-skills/mlops]
- `mono-color` — (a) — Editorial posters rendered as SVG/PNG in shell (Pillow/ImageMagick via pkg) — code-rendered print artwork. [optional-skills/creative]
- `motionsites-web-builder` — (a) — Nova playbook: cinematic sites authored as HTML/CSS/JS files via shell — kept as hers. [skills/nova]
- `nemo-curator` — (b) — LLM training-data curation at scale (GPU/RAPIDS pipeline); not a phone runtime. [optional-skills/mlops]
- `neuroskill-bci` — (b) — Reads live state from NeuroSkill BCI hardware; no BCI device or runtime exists for her. [optional-skills/health]
- `node-inspect-debugger` — (b) — Live Node debugging is an interactive --inspect/CDP session; her shell is non-interactive. [optional-skills/software-development]
- `obliteratus` — (b) — LLM abliteration is GPU model surgery; no such runtime on the phone. [optional-skills/mlops]
- `obsidian` — (a) — An Obsidian vault is a folder of Markdown: read/searched/edited via shell and device_files when the vault lives on the phone's storage. [skills/note-taking]
- `one-three-one-rule` — (a) — Decision-brief writing method — her brain alone. [optional-skills/communication]
- `opencode` — (b) — Delegates coding to the external OpenCode CLI and its account runtime; not one of her runtimes. [optional-skills/autonomous-ai-agents]
- `openhands` — (b) — Delegates coding to the external OpenHands CLI runtime (LiteLLM agent host); not one of her runtimes. [optional-skills/autonomous-ai-agents]
- `openhue` — (b) — Hue control presupposes a paired bridge on the LAN via the OpenHue CLI runtime; smart-home control has no door in her connector set in this build. [optional-skills/smart-home]
- `osint-investigation` — (a) — Public-records investigation via web_search/web_fetch and shell lookups of open sanctions/company data. [optional-skills/research]
- `oss-forensics` — (a) — GitHub supply-chain forensics is git/gh shell work plus web research — read-only investigation. [optional-skills/security]
- `p5js` — (a) — She authors p5.js sketches as HTML/JS files via shell and delivers them; the sketch runs in the reader's browser, authoring is hers. [skills/creative]
- `page-agent` — (a) — Embedding an in-page copilot library is web authoring: the library is added to apps she builds via shell. [optional-skills/web-development]
- `parallel-cli` — (b) — Vendor CLI for Parallel.ai's agent search needs that service's account/API-key runtime; her web_search covers her research needs without it. [optional-skills/research]
- `pdf` — (a) — PDF work runs in her Termux shell via pip (pypdf, reportlab, pdfplumber; OCR via pkg tesseract) on device_files. [skills/productivity]
- `peft` — (b) — LoRA fine-tuning needs GPU training compute; not runnable on the phone. [optional-skills/mlops]
- `pinggy-tunnel` — (b) — A tunnel is a persistent process holding a public endpoint open; her shell is non-interactive and per-call — no persistent tunnel runtime, and no local service of hers to expose. [optional-skills/devops]
- `pixel-art` — (a) — Pixel art generated in shell via pip Pillow with era palettes; file work only. [optional-skills/creative]
- `pokemon-player` — (b) — Plays Pokemon through a headless emulator with live RAM reads — an interactive emulator runtime she does not have. [optional-skills/gaming]
- `polymarket` — (a) — Polymarket's public API via shell curl — markets, prices, orderbooks, history; read-only. [optional-skills/finance]
- `popular-web-designs` — (a) — Design-system knowledge applied to HTML/CSS she writes via shell; knowledge + file authoring only. [skills/creative]
- `pptx-author` — (a) — Decks built headless in shell via pip python-pptx. [optional-skills/finance]
- `pr-lens` — (a) — Animated SVG views of a diff are file authoring: git diff via shell, SVG generated as a file. [optional-skills/software-development]
- `pretext` — (a) — Browser demos are HTML/JS files she authors via shell. [optional-skills/creative]
- `product-price-monitor` — (a) — Price pages read with web_fetch, watches kept by her scheduler (cron in chat), alerts in chat. [skills/productivity]
- `property-listings` — (a) — Listings gathered via web_search/web_fetch and presented in chat; the 'desktop cards' presentation is adapted to her chat cards. [optional-skills/productivity]
- `publish-site` — (a) — Static-site deploys scoped to what her runtimes reach: GitHub Pages via shell git/gh (her GitHub route); token-gated CDNs she has no door for are named out of scope in the skill. [optional-skills/web-development]
- `python-debugpy` — (b) — pdb/debugpy debugging is an interactive REPL/DAP session; her shell is non-interactive. [optional-skills/software-development]
- `pytorch-fsdp` — (b) — Fully-sharded data-parallel training is multi-GPU server work; no such runtime on the phone. [optional-skills/mlops]
- `pytorch-lightning` — (b) — Training loops with distributed support presuppose GPU training hosts; not runnable on the phone. [optional-skills/mlops]
- `qmd` — (a) — Local hybrid search over her notes/docs rebuilt on shell primitives (ripgrep + Python sqlite FTS in Termux) over device files. [optional-skills/research]
- `reddit-reading` — (a) — Read-only Reddit via public JSON endpoints through shell curl / web_fetch; no posting is claimed. [optional-skills/social-media]
- `requesting-code-review` — (a) — Review method: shell scans plus roster workers as reviewers, findings folded by her brain. [skills/software-development]
- `research-paper-writing` — (a) — Paper writing is writing + structure work: her brain, grounded-citations for sources, drafts via shell/google_workspace. [optional-skills/research]
- `rest-graphql-debug` — (a) — API debugging is shell curl work — status, auth, schema, repro — all non-interactive. [optional-skills/software-development]
- `rss-feeds` — (a) — Feed reading/discovery via shell curl + pip feedparser and web_fetch. [optional-skills/research]
- `saelens` — (b) — Sparse-autoencoder training is GPU interpretability compute; not runnable on the phone. [optional-skills/mlops]
- `scrapling` — (b) — Stealth scraping with browser automation and Cloudflare bypass needs a real browser runtime; her web_fetch is text-only and no bypass browser exists on the phone. [optional-skills/research]
- `scrollcraft` — (a) — Scroll-driven landing pages are HTML/CSS/JS files she authors via shell. [optional-skills/web-development]
- `sdlc-review` — (a) — Review method over repos and handoff notes: git/file work via shell, judgement via her brain and roster workers. [skills/devops]
- `segment-anything-model` — (b) — SAM segmentation needs the torch model-inference stack at desktop scale; not installable/runnable on her Termux runtime. [optional-skills/mlops/models]
- `serving-llms-vllm` — (b) — vLLM serving needs GPU hosts; no such runtime on the phone. [optional-skills/mlops/inference]
- `setup-wizard-generator` — (a) — Generates bash setup wizards — script authoring via shell; the wizard is a file she writes. [optional-skills/devops]
- `sherlock` — (a) — Sherlock installs and runs non-interactively in her Termux shell (pip sherlock-project) against public profile endpoints. [optional-skills/security]
- `shop` — (b) — Shop catalog checkout/order tracking needs the Shop account/checkout runtime; her wallet cannot execute purchases (audit P-18). [optional-skills/productivity]
- `simple-english` — (a) — STE100 rewriting is text craft — her brain alone. [optional-skills/creative]
- `simplify-code` — (a) — Parallel cleanup maps directly onto her roster spawning (parallel workers) plus shell edits and tests. [skills/software-development]
- `simpo` — (b) — Preference-alignment training runs are GPU compute; not runnable on the phone. [optional-skills/mlops]
- `siyuan` — (b) — Queries/edits a running SiYuan knowledge-base server; no SiYuan instance exists in her world to connect to. [optional-skills/productivity]
- `sketch` — (a) — Throwaway HTML mockups authored as files via shell for the owner's pick. [optional-skills/creative]
- `slime` — (b) — RL post-training with Megatron/SGLang is GPU-cluster work; not runnable on the phone. [optional-skills/mlops]
- `social-media-content-calendar` — (a) — Campaign planning runs on her brain + nova_calendar; posting legs scoped to doors she actually has (Messenger), the calendar itself is the job. [optional-skills/creative]
- `solana` — (a) — Wallet/token/tx queries against public Solana RPC via shell curl; read-only. [optional-skills/blockchain]
- `songsee` — (a) — Spectrograms/features from audio files via shell (pkg ffmpeg spectrogram filters; pip analysis where wheels exist). [optional-skills/media]
- `songwriting-and-ai-music` — (a) — Songwriting craft and Suno prompt craft run on her brain; the adapted skill delivers lyrics/prompts and names Suno rendering as the owner's step on his own account — she does not claim the audio render. [skills/creative]
- `spike` — (a) — Throwaway experiments are shell work in her Termux workshop. [skills/software-development]
- `stocks` — (a) — Quotes/history via Yahoo's public endpoints through shell curl / web_fetch. [optional-skills/finance]
- `stripe-link-cli` — (b) — Agent payments through the Stripe Link CLI presuppose a payment-execution runtime; her Wallet is a credential drawer with no checkout payment action (audit P-18). [optional-skills/payments]
- `stripe-projects` — (b) — Provisioning SaaS via Stripe Projects needs a Stripe merchant CLI/account runtime; Stripe is not among her connector doors. [optional-skills/payments]
- `subagent-driven-development` — (a) — Plan execution via subagents maps onto her roster spawning (parallel workers) with two-stage review. [optional-skills/software-development]
- `system-atlas` — (a) — Isometric atlases authored as explorable HTML files via shell. [optional-skills/creative]
- `systematic-debugging` — (a) — Debugging method executed with shell (logs, tests, git) and her brain. [skills/software-development]
- `teams-meeting-pipeline` — (b) — Needs a Microsoft Teams/Graph tenant runtime — subscriptions and replay against Microsoft Graph; no Teams door exists in her connector set. [skills/productivity]
- `telephony` — (b) — Twilio provisioning/calls need a Twilio account runtime; her telephony is the phone itself (call_phone, sms) — the Twilio job has no door. [optional-skills/productivity]
- `tensorrt-llm` — (b) — TensorRT-LLM is NVIDIA GPU inference compilation; no NVIDIA runtime on the phone. [optional-skills/mlops]
- `test-driven-development` — (a) — TDD method executed in her Termux shell workshop (test runners via pkg/pip/npm). [skills/software-development]
- `tldraw-offline` — (b) — Driving/scripting a live tldraw canvas needs an interactive JS/browser session; her web tools are text-only and her shell is non-interactive. [optional-skills/creative]
- `torchtitan` — (b) — LLM pretraining at scale (4D parallelism) is GPU-cluster work; not runnable on the phone. [optional-skills/mlops]
- `unbroker` — (b) — Data-broker removal is per-broker interactive web flows (accounts, identity documents, form sessions); her web tools are text-only with no login walls crossed. [optional-skills/security]
- `unreal-mcp` — (b) — Automates the Unreal Engine editor on a desktop; no Unreal runtime exists for her. [optional-skills/creative]
- `unsloth` — (b) — Unsloth fine-tuning needs GPU training compute; not runnable on the phone. [optional-skills/mlops/training]
- `watchers` — (a) — Polling RSS/JSON/GitHub with watermark dedup maps onto shell curl/python (pip feedparser) plus her scheduler; state files in Termux home. [optional-skills/devops]
- `web-pentest` — (b) — Proof-based web exploitation chains on interactive tooling (intercepting proxy/browser proof sessions); her shell is non-interactive and her web access text-only. [optional-skills/security]
- `weekly-review-planning` — (a) — Runs on nova_calendar/device_calendar, her memory and her brain — a planning method, no foreign runtime. [skills/productivity]
- `workshop` — (a) — Nova playbook for code work in her Termux shell workshop — kept as hers. [skills/nova]
- `xurl` — (b) — X/Twitter via the xurl CLI needs an X developer-app credential runtime; X is not among her connector doors. [skills/social-media]
- `youtube-content` — (a) — Transcripts fetched via shell (pip yt-dlp) or web_fetch on public pages; summaries/threads written by her brain. [skills/media]

## Reference parity set — /opt/muse/skills, 58 skills: 33 (a) (of which 24 authored in new, 9 already hers under another name), 25 (b)

- `advertising-campaigns` — (b) — Meta Ads manager work needs the Meta Business door; Nova's Meta Business tile is NO_DOOR in this build — the job cannot run.
- `app-creation` — (a-merged) — Doable on her toolset (Termux builder) and already hers as nova/workshop + nova/builds-and-delivery — one skill per job, so no second copy ships.
- `avatar-dance-videos` — (b) — Avatar video generation/editing pipeline (the reference platform's avatar tools) has no counterpart runtime on the phone.
- `business-finance` — (a-new) — Business finance guidance/analysis runs on her brain plus spreadsheet work in shell/google_workspace — authored in as hers (finance/business-finance).
- `custom-connector-setup` — (b) — the reference platform's secure connection flow (vault capture pages, connector registry) is platform machinery Nova does not carry; her connectors are the fixed doors of this build.
- `customer-outreach` — (a-new) — Outreach drafting/sending runs on her Gmail/AgentMail doors — authored in as hers (email/customer-outreach).
- `device-data` — (a-new) — Reading her cached contacts/calendar runs on her contacts and device_calendar tools — authored in as hers (productivity/device-data).
- `documents` — (a-merged) — Document work is already hers as microsoft-office + pdf + google-workspace (shell/Google doors) — one skill set per job.
- `email-management` — (a-merged) — Already hers as email-inbox-triage + nova/accounts-and-mail on the Gmail/AgentMail doors.
- `event-tickets` — (b) — Ticket buying/transfer needs the Ticketmaster-class checkout door; no ticket door or checkout payment exists in this build.
- `file-hosting` — (a-new) — Sharing a file with a link runs on her Google Drive door (google_workspace) — authored in as hers (productivity/file-hosting).
- `financial-planning` — (a-new) — Planning from the owner's numbers runs on her brain + Sheets/shell models; Plaid is probe-only and the skill says so — authored in as hers (finance/financial-planning).
- `fitness-tracking` — (b) — Reviewing synced activity/sleep data needs a health-data door (Health Connect class); no health connector has a door in this build.
- `flight-booking` — (b) — Booking needs live fare inventory + checkout (Duffel/airline door); no flight door or payment execution exists in this build.
- `flight-tracking` — (a-new) — Public flight status via web_search/web_fetch — authored in as hers (research/flight-tracking).
- `forget` — (a-new) — Forgetting is her own memory machinery (layered files, delete + verify) — authored in as hers (nova/forget).
- `form-design` — (a-new) — Forms built through her google_workspace door (Google Forms/Docs) or as HTML files via shell — authored in as hers (productivity/form-design).
- `generate_podcast` — (b) — Podcast production needs multi-voice audio rendering to file plus publishing; her speak is live phone TTS only — no audio-production runtime.
- `goals` — (a-new) — Goals are her nova_tabs Goals surface plus memory — authored in as hers (nova/goals).
- `groceries` — (b) — Grocery ordering needs the Instacart/store door and checkout; no grocery door exists in this build.
- `health-review` — (a-new) — Organising records the owner hands her (device_files) into a clinician-ready summary is brain + file work — authored in as hers (health/health-review).
- `home-control` — (b) — Smart-home control needs a home-platform door; no smart-home connector has a door in this build.
- `home-search` — (a-new) — Home/rental search and comparison via web_search/web_fetch — authored in as hers (research/home-search).
- `hotel-booking` — (b) — Booking needs a lodging door (Expedia-class) + payment execution; neither exists in this build.
- `image-search` — (a-new) — Image search via web_search with source pages — authored in as hers (research/image-search).
- `knowledge-organization` — (a-merged) — Already hers as llm-wiki + obsidian + her memory machinery — one skill set per job.
- `live-page-checks` — (a-new) — Current price/stock checks via web_fetch on the product page — authored in as hers (web/live-page-checks).
- `marketplaces` — (b) — Marketplace buying/selling runs inside logged-in marketplace sessions (eBay/Facebook); her web tools cross no login walls and Marketplace tiles are NO_DOOR.
- `media-library` — (a-new) — Searching/inspecting the owner's photos on the device runs on device_files plus her brain's photo reading — authored in as hers (media/media-library).
- `meeting-follow-up` — (a-merged) — Already hers as meeting-action-items (+ document-to-action-items) on the same inputs.
- `messaging` — (a-new) — Messaging runs on her Messenger route (she opens the app) and sms — authored in as hers (communication/messaging).
- `mortgage-comparison` — (a-new) — Mortgage comparison from public lender data via web_search/web_fetch + shell maths — authored in as hers (finance/mortgage-comparison).
- `muse-early-access` — (b) — the reference platform's own early-access program administration — platform machinery of another product; not a job on her toolset.
- `muse-feedback` — (b) — Filing feedback into the reference platform's product pipeline — another product's internal route; no such door exists for her.
- `muse_db` — (b) — Direct queries over the reference platform's internal database — platform-internal runtime that does not exist on the phone.
- `music-discovery` — (b) — Discovery-to-playback runs on the Spotify door; Spotify is NO_DOOR in this build, so the job (library/playlists/playback) cannot run.
- `place-discovery` — (a-new) — Place finding/comparison via web_search/web_fetch and the maps skill's public APIs — authored in as hers (research/place-discovery).
- `remember-products` — (a-new) — Remembered products live in her memory files and are re-shown from them — authored in as hers (productivity/remember-products).
- `restaurant-reservations` — (b) — Booking a table needs a reservation door (OpenTable-class); no such door exists in this build.
- `scheduling` — (a-merged) — Already hers across nova_calendar + device_calendar + google_workspace — one skill set per job.
- `self-awareness` — (b) — the reference platform's self-knowledge corpus skill describes another agent's bundled self-documents; Nova's self-knowledge bundle was removed by owner order (vc90) — the job is not hers to ship.
- `share-ideas` — (a-new) — Ideas are her nova_tabs Ideas surface — authored in as hers (nova/share-ideas).
- `shopping` — (b) — Shopping-to-checkout needs catalog checkout + wallet payment execution; her Wallet cannot pay (audit P-18) and no UCP/Shop door exists in this build.
- `smb-product-shots` — (b) — Product-shot generation is image generation; she has no image-generation tool.
- `social-content-performance` — (b) — Social analytics run on Instagram/Facebook insights doors; both are NO_DOOR in this build.
- `social-publishing` — (b) — Publishing runs on Instagram/Threads doors; both are NO_DOOR in this build.
- `spoken-audio` — (a-merged) — Already hers as the speak leg of nova/media-and-voice (phone TTS).
- `store-operations` — (b) — Store operations run on the Shopify door; no Shopify door exists in this build.
- `style-tryon` — (b) — Try-on rendering is image generation/compositing of the owner's photo; she has no image-generation tool.
- `subscription-status` — (b) — the reference platform's subscription/plan accounting is another product's billing surface; no such door exists for her.
- `task-management` — (a-new) — Task tracking runs on nova_calendar/nova_tabs + memory — authored in as hers (productivity/task-management).
- `transcribe-recordings` — (a-new) — Transcription runs in her Termux shell (pkg ffmpeg + pip speech-to-text tooling) on files from device_files — authored in as hers (media/transcribe-recordings).
- `translation` — (a-new) — Translation is her brain's own capability, in chat and over files — authored in as hers (communication/translation).
- `trip-planning` — (a-new) — Trip planning (research, itinerary, comparison) via web_search/web_fetch + her calendar — authored in as hers (research/trip-planning); booking legs stay with the owner, named in the skill.
- `trip-transport` — (a-merged) — Ground-transport comparison folds into trip-planning as authored for her — one skill per job.
- `wearables-comms` — (b) — Wearable messaging/notification relays need a paired-wearable runtime; none exists in her toolset.
- `wide-research` — (a-new) — Wide multi-source research runs on web_search/web_fetch + roster workers in parallel — authored in as hers (research/wide-research).
- `workout-planning` — (a-merged) — Already hers as fitness-nutrition (planning from public program/nutrition data).

## Final shipped library: 131 skills, all (a), all under assets/skills/ in one library.
Renames: `hermes-agent-skill-authoring` ships as `skill-authoring`. The 7 Nova playbooks all stand as (a).
Auxiliary files that rode inside old skill folders (references/, templates/, scripts/) do not ship: each
shipped SKILL.md is self-contained, so nothing in the library points at a file or runtime that is not there.

## vc94 addendum (Order 12, owner 2026-11-19) — connector removal

`google-workspace` is REMOVED from the shipped library: the Google
connector and the google_workspace tool it ran on were removed entire
in vc94 (Order 12 — all connectors out except AgentMail). Its index
entries (nova-skills-index.json, marketplace/catalogue.json) are
removed with it. **Final shipped library: 130 skills**, all (a), all
under assets/skills/ in one library. The remaining skills' tool-list
lines were swept of the removed tool in the same build; the skills
whose method text named the removed doors (accounts-and-mail,
customer-outreach, file-hosting, form-design, business-finance,
financial-planning, translation) were rewritten to the surviving
doors (AgentMail, device_files, shell) — their dispositions stand.


# APPENDIX - vc207 freeze dispositions and re-pin register

Freeze coordinator's disposition register for the Linux repair
(owner-approved; the designed fix from
~/workspace/nova-apk-road-investigation/REPORT.md section (d) /
Suspect 1). Scope: the repair ONLY — extraction exec-bit repair
(NovaLinux chmodTree extended to opt + lib/jvm), a self-heal
exec-bit leg (NovaSelfHeal), and the honest READY probe
(PROBE_SCRIPT gains the aapt2 leg). No other behaviour changes.

## Re-pin register (RP-207-*)

- RP-207-P1 — Vc107LinuxFixture `identity.probe-script`: the
  pinned PROBE_SCRIPT literal moves from "echo nova-probe &&
  python3 --version" to "echo nova-probe && python3 --version &&
  \"$APK_TOOLS_HOME/bin/aapt2\" version" — the probe text is the
  very thing Leg 3 changes by the owner's order; the pin moves
  with it, in the fixture's own correction form. Measured:
  Vc107LinuxFixture 163 passed, 0 failed after the re-pin.

## Gate dispositions (D-207-*)

- D-207-1 — Base damage restored, not delta: the tree as
  received was missing project/jniLibs/arm64-v8a/
  liblitertlm_jni.so (restored from the shipped vc206 baked
  APK, MD5 c21fa203...), project/jniLibs/arm64-v8a/
  libnova_llama.so (same source, MD5 18ec9e71...), and
  project/libs/litertlm-android-0.19.1.aar (from the vc206
  tree, MD5 929609e6...). During the proof attempts,
  project/assets/linux-payload.zip also vanished from the
  tree; restored from the vc206 tree, SHA-256 2ebe7554... —
  exactly the payload pin of record. The first BUILD OK APK
  (252 assets, no payload) was discarded as proof; the proof
  of record is the re-run on the whole tree (253 assets).

---

# APPENDIX — vc208 freeze (THE AUDIT FIXES, v15.5.116)

Carried forward beside the vc208 tree: PART ONE (the vc92
skills record) and the vc207 appendix stand as written.
This appendix is the vc208 freeze coordinator's own
register. Scope: exactly the five audit fixes of
~/workspace/nova-vc206/AUDIT-DEEP-DIVE.md — the daemon
rule-flag wire, the daemon CHECK-gate separation, the two
wrong-direction strings, the dead self-drive entry (+ its
two dead-only settings arms), and the helper's leftover
binder-delivery machinery in NovaDirectApi. Nothing else.

## Re-pin register (RP-208-*)

- RP-208-1 — SecureSettingsFixture check D4: the
  walkthroughOffer pin "the offer names the Settings home"
  (offer contains "Her rooted permission") described the
  direction audit break B-2 removes on the owner's order —
  the "Her rooted permission" Settings section was removed
  in vc206 and the offer must no longer send him there.
  The pin moves to the negative form in the fixture's own
  correction style: the offer names NO removed section
  (!contains "Settings › Permissions › Her rooted
  permission"); the chat door it names instead is pinned
  by the standing D3 check ("show me the grant").

## Gate dispositions (D-208-*)

- D-208-1 — The gate (refuseOwnPackage) is untouched by
  this delta; vc207's dispositions carry forward unchanged
  (the parent's standing grant of record: builds 104+ build
  gate-in; the lift order is not this lane's to execute).
- RP-208-2 — SecureSettingsFixture checks I7, I8, M8, M9:
  four pins of the vc206-removed surface (the "Her rooted
  permission" Settings section's title + live grant read,
  the helper's direct-route suppression line in the grant
  door, and Bluetooth's card on the Settings page). They
  fail IDENTICALLY on the untouched vc207 base — measured:
  every needle is absent from the vc207 sources (grep
  counts 0), so they went stale at the vc206 removal,
  which no runner carrying this fixture has run since.
  Each pin moves to the current truth, in the fixture's
  correction form: I7 — Settings renders no removed
  section (!contains the section title); I8 — the grant
  is read live at the door that stands (NovaChatDoors
  contains NovaSecureSettings.held(), at the "show me the
  grant" door itself); M8 — the door carries no
  direct-route suppression assignment; M9 — Bluetooth's
  state line stands in NovaBluetoothAdapter
  (settingsRoadLine) and no Settings card carries it.
  No production behaviour moves under this re-pin.


## vc209 appendix — this lane's register (2026-11-30)
- STEER (owner, 2026-11-30 12:39 EST): Section 2 added — she learns her source; self-heal knows the fix.
- STEER (owner, 2026-11-30 12:40 EST): Section 2 widened — she learns her framework + ALL components; roster derived from shipped census, fixture-proven equal.
- STEER (owner, 2026-11-30 12:43 EST): Section 3 added — fisheye eyes (wide vision intake pass; whole frame, no warp substitution, no new capture powers).
- REMOVAL (owner, 2026-11-30 12:44 EST): Section 3 (fisheye eyes) cancelled whole; investigation only, zero tree edits, nothing backed out.
- RP-209-1 (FREEZE RE-PIN, vc129 rule): TOOLS_BUDGET_CHARS
  re-derived — measured all-connected WORKING maximum
  92,993 (this freeze's Vc108 readout; Section 1's
  build_app description + stamp-parameter growth naming
  the hers mode moved it past 92,750) + 250 = 93,243 ->
  93,250. NovaBrains constant + Vc124 mirror + Vc108
  budget check re-pinned together. 92,750 superseded.
- RP-209-2 (FREEZE RE-PIN): Vc108 full-array band moved
  +508 at vc129's exact offsets (-624 / +176, width 800):
  99,275 -> 99,783 measured, band 99,159..99,959 — the
  same 508 of description growth in the full OA array.

## vc210 appendix (v15.5.118 — Master Record core boot; TABS section restored whole + Marketing row; Blockers tab removed)
- RP-210-1 (FREEZE RE-PIN, vc129 rule): NovaPermanentBudget
  BUDGET_CHARS re-derived — §A's Master Record joins the
  permanent fixed pool (promptHead ride: 9,345 chars + 2
  separator). Fa6's method re-measured on this tree: the
  pre-§A all-caps worst case reads 81,721 (the SO-93-5
  measure, unchanged); new measured max 91,068 + 250 =
  91,318 -> 91,300. NovaPermanentBudget constant +
  Vc108PermanentBudgetFixture's const pin, fa6 fixed-pool
  leg (master asset + ride now counted), fa1 / fa1-floor /
  fa4 scenario bases (each moved +9,350 with the cap, the
  fixture's own tradition) re-pinned together. 81,950
  superseded.
- RP-210-2 (FREEZE RE-PIN): Vc92LaneHFixture
  p17.category-count 21 -> 20 — §C removes the "blockers"
  Settings category whole. The census intent (every
  category dispatches and titles) stands.
- RP-210-3 (FREEZE RE-PIN): SlashCommandsGFixture census
  93 -> 92 (nothing connected) and 108 -> 107 (all
  connected) — the removed category's generated PAGE
  command leaves the slash census with it (the registry
  generates one per CATEGORIES entry).
- RP-210-4 (KEPT KEY, §C): the settings record
  "wallMechanics" (NovaWallMechanics.STORE_KEY — his
  per-blocker entries, display choices and the master
  mode in one record) is KEPT whole with its standing
  defaults. Removing the Blockers tab orphans it as an
  editing surface only; the narration machinery
  (NovaTurnWall, NovaBlockerLog, the Permissions master
  card) reads and writes the same record as shipped.
- RP-210-5 (FREEZE RE-PIN): PanelGesturesFixture Leg 5 —
  vc205's four TABS-absence pins flip to presence pins
  over the same seams (§B restores the section whole).
  Legs 1–4 (the vc205 pill/scrim/swipe/close legs) are
  unmoved and re-run green.
- RP-210-6 (FREEZE RE-PIN): BlockerMasterFixture §9 —
  9.7/9.8: the doors census pins (10 call sites / 3
  if-gates) stood STALE ON THE vc209 BASE ITSELF
  (measured identical on the untouched base and on this
  tree: 12 call sites / 4 if-gates in NovaChatDoors.kt —
  the census grew in an earlier build; this lane touches
  neither). Pins corrected to the measured standing fact.
  9.10: the master card's line reworded by §C (the
  record, not the tab) — pin follows the new sentence's
  verbatim tail. 9.11: the pad's saveDisplayMode call
  stood on the removed tab and is out with it; the pin
  now asserts the machinery functions stand in
  NovaWallMechanics and the settings-side call is gone.
- RP-210-7 (FREEZE RE-PIN): Vc135CoverageFixture §14 —
  the strip-form docs census (docs root holds no .md,
  one document under docs/) moves with §A: the Master
  Record's ordered Docs seat is the docs root, so the
  root holds exactly master-record.md and docs/ holds
  two documents (Soul + master). The leg's intent — the
  stripped documents LIBRARY does not ship (no map, no
  library tree) — stands unchanged.
- RP-210-8 (FREEZE RE-PIN): the §A Docs seat's census
  legs — Vc137IndexesFixture budget.docs-census 1 -> 2
  documents (Soul + Master Record); Vc92LaneHFixture
  p7.final-set-exact gains master-record.md beside
  prompts/soul.md; Vc118CreatorFixture F-C4 seat law
  gains assets/docs/master-record.md as a designed seat
  for the owner's name (his own document, his credit
  form — the bare-Airon leg stands unmoved). The
  stripped documents LIBRARY stays out in every leg.

## vc210 AMENDMENT appendix (Google doors out, 2026-11-30, owner's order)
- RP-210G-1: Tool census 67 -> 64 (gmail, gcal, gdrive out of ALL_TOOL_NAMES, both schema branches, both hardcoded full arrays, NovaChat dispatch, NovaConnectorTools.CONNECTOR_TOOLS 15 -> 12). Carriers: Vc108ToolLoadingFixture census legs, McpMarketplaceFixture 7.1/7.2/7.3 (RP-210G-4), SubAgentsFixture census legs (RP-210G-5).
- RP-210G-2: TOOLS_BUDGET_CHARS 93,250 -> 89,250, re-derived by the vc129 rule on the amended tree's measured all-connected WORKING maximum 89,020 (Vc108ToolLoadingFixture readout; delta vs vc209's 92,993 = exactly 3,973, the three tools' working-seat forms). Carriers: NovaBrains constant + derivation comment, Vc108ToolLoadingFixture V7 leg, Vc124ApkFixture budget mirror leg.
- RP-210G-3: Slash census — disconnected UNCHANGED 92 (the removed tools were connector-gated); all-connected 107 -> 104. Carrier: SlashCommandsGFixture G3 legs.
- RP-210G-4: McpMarketplaceFixture order pins shift -3 after the connector block (browser_job 51 -> 48; tail blocks 59-62/63-66 -> 56-59/60-63).
- RP-210G-5: SubAgentsFixture census legs 67 -> 64 (names, full OA/G array lengths, the five's positions 54-58 -> 51-55, browser_job pin 51 -> 48).
- RP-210G-6: Vc108ToolLoadingFixture full-OA-array trim band re-based: measured fullLen 99,783 -> 95,810 (delta exactly 3,973); band at the vc129 offsets (-624 / +176) = 95,186..95,986.
- RP-210G-7: ConnectorsFixture reworked — census 19 -> 16 tiles; the standing seven of the vc206 ten pinned at their seams; the three Google doors pinned ABSENT at every seam (tiles, descriptions, colours, cards, caps, CONNECTOR_TOOLS, NAMES, CLIENT_IDS, chat dispatch, detail dispatch, door/tool files).

---

# vc210 AMENDMENT appendix — "Her rooted permission" section back (RP-210G)

Appended 2026-11-30 by the grant amendment lane (work copy
~/workspace/nova-vc210-grant/). The register above is the frozen vc210
register carried forward byte-identical; the amendment's own entries
follow, numbered RP-210G-*.

- RP-210G-0 (2026-11-30): amendment opened on the owner's order
  (15:58 EST, "Add it back"). Base = frozen vc210 tree, copied to
  ~/workspace/nova-vc210-grant/tree; stamps unchanged (210 / 15.5.118).
- RP-210G-1 (2026-11-30): MasterBootFixture's two owner-file legs
  (asset.sha256==owner.sha256, asset.bytes==owner.bytes) FAIL in this
  lane's run — against the OWNER'S CURRENT file
  (~/workspace/your_files/Nova-Master-Heart-and-Knowledge-Record.md,
  now SHA-256 1d8caecc…, 9,314 B). The shipped asset stands at the
  vc210 freeze pin (629120e7…, 9,437 B) and is byte-identical between
  the frozen tree and this amendment's tree — the owner's file
  changed AFTER the vc210 freeze. Not caused by this amendment, not
  fixable inside it (re-embedding the owner's current text is a §A
  change, the parent's call at merge/bake). Every other MasterBoot
  leg passes (15/2). The presence proof's master-record leg, which
  pins the FREEZE value 629120e7…, passes.
- RP-210G-2 (2026-11-30): this lane's root DISPOSITIONS.md is the
  frozen vc210 register carried forward byte-identical + this
  appendix (the standing register form; Vc92SkillsFixture reads the
  register beside the tree — its existence leg and its 250-entry
  coverage legs pass on the carried-forward file).
- RP-210G-3 (2026-11-30): NO other re-pins. The Settings category
  census is unmoved (20 — the restoration adds a section INSIDE the
  Permissions page, not a category); the slash census is unmoved
  (92 / 107, SlashCommandsGFixture 34/0); TOOLS_BUDGET_CHARS unmoved
  (Vc108PermanentBudgetFixture 54/0); the SelfKnowledge roster
  derivation stays equal by construction (SelfKnowledgeFixture
  ALL PASS).

## vc210 AMENDMENT — MASTER RECORD REPLACED (2026-11-30)
- RP-210-9 (2026-11-30): the owner replaced the Master Record with his new version of record ("Replace it with this one", 16:30 EST; file saved verbatim from his 16:29 EST message). Asset assets/docs/master-record.md: SHA-256 629120e75d8564017c4066d474fb6bddd125376545afd600ef1dfaa7ff53214c / 9,437 B / 9,345 chars → SHA-256 1d8caecc27701e18602e6a1bf8bf02fc5c769c308015c91ebfbe9961325fe8a2 / 9,314 B / 9,224 chars (byte-identical copy of ~/workspace/your_files/Nova-Master-Heart-and-Knowledge-Record.md, never retyped). The smaller ride re-derives the permanent-budget guard by the vc129 rule: promptHead ride 9,345+2 = 9,347 → 9,224+2 = 9,226 (−121); fa6 measured max 91,068 → 90,947; 90,947 + 250 = 91,197 → 91,200. BUDGET_CHARS 91,300 → 91,200 (NovaPermanentBudget.kt, derivation in the constant's doc). Re-pinned in step: Vc108PermanentBudgetFixture (const leg + fa1 scenario 94,350/79,350 → 94,250/79,250, resulting 90,050 → 89,950 + fa4 fixed base 79,350 → 79,250) and MasterBootFixture (budget leg 91300 → 91200). MasterBootFixture's asset legs are self-deriving (SHA/byte equality against the owner's live file) and needed no pin change. Nothing else re-pinned.

---

# vc210 MERGE appendix — the three amendments on one tree (RP-210M)

Appended 2026-11-30 by the parent merge authority (work copy
~/workspace/nova-vc210-merged/). The register above is the frozen vc210
register + the three amendment appendices carried forward verbatim.

- RP-210M-1 (2026-11-30): ID COLLISION NAMED — the Google-doors-out lane
  and the grant-section lane both numbered their appendices RP-210G-*.
  In this register: RP-210G-1..7 under the "Google doors out" appendix
  heading belong to the gout lane; RP-210G-0..3 under the "Her rooted
  permission" appendix heading belong to the grant lane. Neither set is
  renumbered (each lane's report and fixtures cite its own); cite by
  lane name + number. The record lane's entry is RP-210-9.
- RP-210M-2 (2026-11-30): merged tree = frozen vc210 base + the union of
  the three lane deltas, verified by full-tree diff (merged vs base ==
  union of lane deltas; merged vs each lane == the other two lanes'
  deltas). The brief's expected single-file budget overlap does not
  exist in source: BUDGET_CHARS lives in NovaPermanentBudget.kt
  (record lane, 91,200, RP-210-9 derivation in the file) and
  TOOLS_BUDGET_CHARS lives in NovaBrains.kt (gout lane, 89,250,
  RP-210G-2 derivation) — disjoint files, both final values and both
  derivations stand in the merged tree, verified by diff and grep.
- RP-210M-3 (2026-11-30): the grant lane's RP-210G-1 and the gout
  lane's Findings named the same pre-existing condition — MasterBoot's
  owner-file legs failing against the owner's post-freeze file. The
  record amendment (RP-210-9) resolves it: the merged tree's asset is
  byte-identical to the owner's current file (SHA-256 1d8caecc…), so
  those legs are expected GREEN on the merged tree.

# APPENDIX — vc211 freeze (v15.5.119 — the eight-leg build: §A export→Downloads · §B in-hand files · §C never-forget · §D her source workshop · §E compile-check · §H emoji · §I daemon out · §J marketing out; §F + §G removed by the owner's steers 8+9+10, 2026-11-30)
## RP-211-1 — BUDGET_CHARS 91,200 → 96,250 (NovaPermanentBudget.kt)
Derivation (the vc129 rule: measured max + 250, rounded to the nearest
50), Fa6's method on this tree. The vc210-amendment measured max was
90,947. vc211 adds three capped rides to NovaContext.assemblePrompt:
§B's in-hand ride at its cap (NovaInHandFiles.RIDE_TOTAL_CAP = 2,400),
§C's recent-record digest at its cap (NovaRecentRecord.DIGEST_CAP =
1,800), and §D's source-workshop standing line as extended by §E's
steer to name the compile check (855 chars + the 2-char separator =
857). New measured max 90,947 + 2,400 + 1,800 + 857 = 96,004;
96,004 + 250 = 96,254 → 96,250. The budget fixture's fa6 all-caps
## RP-211-2 — Budget fixture re-pins (Vc108PermanentBudgetFixture.kt, MasterBootFixture.kt)
The tradition of record: when the cap moves, the fixture's scenarios
move WITH it by the same delta (+5,050), keeping every sub-budget and
margin identical, with the reason written at each leg.
- const pin: 91,200 → 96,250 (RP-211-1), derivation chain extended.
- fa1: plan(94,250 / 79,250) → plan(99,300 / 84,300); sub-budget stays
  11,950; demote set unchanged (30 goals + m2..m14 = 4,300 chars);
  resulting total 89,950 → 95,000.
- fa1f: plan(97,950 / 87,950) → plan(103,000 / 93,000); sub-budget
  3,250 stays below the 4,000 floor; demote-to-floor set unchanged
  (f0..f59); resulting total 91,950 → 97,000, still flagged over.
- fa4: fixed base 79,250 → 84,300; the first assembly stands over the
  budget by the same margin (+3,050).
- fa6: the all-caps formula gains the three vc211 rides at cap —
  NovaInHandFiles.RIDE_TOTAL_CAP (2,400) + NovaRecentRecord
  .DIGEST_CAP (1,800) + the §D/§E workshop line (857) — so the
  measured worst case reads 96,004 < 96,250.
- MasterBootFixture: its budget pin 91,200 → 96,250 (RP-211-1).

## RP-211-3 — G1 scan exemption (gates/source_scan_exemptions.txt)One new named exemption, landed PRE-freeze in the codebase's own
form: NovaSourceWork.kt / High-entropy token / shape
"APK_TOOLS_HOME/platforms" — the matched token is the android.jar
path (APK_TOOLS_HOME/platforms/android-35/android, entropy 4.55)
inside §E's shipped compile-check script text. This is the
already-adjudicated script-path shape: the identical shape stands
exempt for NovaLinux.kt's shipped packaging script since vc125.
Not a credential; a different value at the site still fails.

## RP-211-4 — TOOLS_BUDGET_CHARS re-derivation (§F's diff tool + shell cwd)
§F adds ONE tool (diff_files, tail-appended in ALL_TOOL_NAMES,
TOOL_CORE, oaToolFor/gToolFor, allOaTools/allGTools — 65 tools in
all) and one optional arg (cwd) on the standing shell tool. The
tools budget is re-derived by the vc129 rule from the measured
all-connected WORKING seat once the tree builds; the measured
figure and the new pin are recorded here when measured (the
Vc108ToolLoadingFixture V7 pin moves with it).

## RP-211-5 — BUDGET_CHARS 96,250 → 96,650 (§F prose)
§F's steer extends §D's source-workshop standing line again (the
diff tool, the diff door, the terminal rooting + shell cwd):
855 → 1,237 chars (+2 separator = 1,239 ride). New measured max
90,947 + 2,400 + 1,800 + 1,239 = 96,386; +250 = 96,636 → 96,650.
The RP-211-2 fixture scenarios move +400 more with the cap (fa1
99,700/84,700 → 95,400; fa1f 103,400/93,400 → 97,400; fa4 base
84,700; fa6 workshop term 1,239); MasterBootFixture's pin moves
to 96,650.

## RP-211-4 (COMPLETED) — TOOLS_BUDGET_CHARS 89,250 → 90,300
Measured on host against the built classes: the diff tool's OA
form is 725 chars; the shell tool's OA form grew 1,709 → 1,989
(+280) by its cwd arg (old form measured against the merged-118
classes). All-connected WORKING maximum: 89,020 + 725 + 280 =
90,025; +250 = 90,275 → 90,300 by the vc129 rule (the tie rounds
up so the +250 slack stands whole). Pins moved: NovaBrains'
constant + derivation doc, Vc108ToolLoadingFixture's V7 pin,
Vc124ApkFixture's budget pin. Roster 64 → 65 tools.

## RP-211-6 — Slash census re-pins (§F's diff tool)
diff_files is curated in NovaSlashRegistry ("/diff", group
"Linux & building") — no tool stands raw. The slash census
moves +1 on both forms: disconnected 92 → 93 (53 tools shown),
all-connected 104 → 105 (65 tools + 40 non-tool).
SlashCommandsGFixture's two G3 pins moved with the reason
written at each.

## RP-211-7 — §I: the daemon entity removed, duties rehomed
NovaDaemon.kt deleted; its duties live in NovaWorkServiceDuties.kt
(the work service's logic file), driven by NovaWorkService +
NovaCron. Renames of record: ensureDaemon → ensureWorkService
(NovaWorkService, NovaCron, NovaCronReceiver); journal source
"daemon" → "work-service" (new records only); store keys
daemonGuard.v1/daemonJobCard.v1/daemonCatch.v1 →
workGuard.v1/workJobCard.v1/workCatch.v1 with one-time adoption
of the pre-§I state on first read (LEGACY_* constants); repair
id "daemon-restart-leg" → "work-service-restart-leg"; lesson key
prefix "daemon job:" → "work service job:". Fixtures re-pointed:
DaemonFixture → WorkServiceFixture, DaemonCatchFixture →
WorkServiceCatchFixture, AuditFixFixture's references. Retained
daemon words are inventoried in FREEZE-REPORT §I (hard-outs,
historical citations, platform vocabulary, library content).

## RP-211-8 — §J marketing OUT: census + slash re-pins (owner order 2026-11-30 20:57 EST, confirmed 21:06 EST)
- Tools 65 → 63 (marketing + §F's diff_files both out; the roster tail returns to "bus_sync"). ALL_TOOL_NAMES, TOOL_CORE, oaToolFor/gToolFor branches, allOaTools/allGTools puts, the NovaChat dispatch branch, NovaSlashRegistry curation, NovaAgentPerms read-action entry, NovaStepsView step label/icon entries: marketing removed at every site. Engine + door files deleted; the ic_tab_marketing drawable deleted; the TABS row removed (TAB_IDS back to the six; saved orders carrying "marketing" drop it at tabOrder like every retired id).
- Slash census: disconnected 93 → 91 (51 tools shown + 40), all-connected 105 → 103 (63 tools + 40). SlashCommandsGFixture G3 legs re-pinned.
- Census fixtures re-pinned: Vc108ToolLoadingFixture (census list 63, core set, V7 per RP-211-10), McpMarketplaceFixture (7.1/7.3: 63, tail [adversarial_verify, bus_sync]), SubAgentsFixture (63), ConnectorsFixture (tail note), TabsRestoreFixture (six-row set + marketing absence legs).
- MarketingEngineFixture DELETED, replaced by MarketingAbsenceFixture (J1–J5: files/tool/slash/tab absent; the MARKETPLACE stands whole — NovaMarketplace.kt, search_marketplace, skill_shelf untouched).
- NOT removed (named): the word "marketing" in NovaLinkify's linkify word list and NovaRoster's "launch" keyword set — generic vocabulary of shared machinery, not the capability. The roster briefs the engine named are shared roster workers and stay. Removal-note comments in edited files record the cut (the tree's standing practice, as with the Google-out notes in 118).

## RP-211-9 — §F REVERSED OUT (owner steers 8+9, 2026-11-30 21:00 + 21:05 EST: "she has diff and terminal already"; "§F: OUT entirely")
- Everything §F added under steer 3 is removed: the diff_files tool (roster/TOOL_CORE/declarations/arrays/dispatch — census leg in RP-211-8), the shell tool's cwd arg (schema + runShellTool resolution), NovaLinuxCore.workAreaCwd + normalizePath, NovaChatDoors.rootChatTermAt + the workshop-open rooting, the "diff my source workshop" ShowDiff door (steer 8 allowed keeping it as §D-diff surfacing; steer 9's "OUT entirely" removes it — §D's filed diff machinery (diffTrees/lineDiff/sessionNote + the FileSession door) is §D's own and STANDS), and NovaSourceWorkCore.diffTwo.
- Grounds (the owner's, verified in the shipped code): her shell tool already cds inside her Linux and /term already tracks the session cwd; diffs already stream in her chat; her Linux carries diff. §F duplicated standing roads.
- SourceWorkFixture F-legs rewritten as absence legs (F1–F3) + the F5 own-package-refusal proof, re-pointed at the standing pipeline predicate (it stands regardless of §F). RP-211-4 and RP-211-6 are superseded by this entry + RP-211-8/RP-211-10.

## RP-211-10 — TOOLS_BUDGET_CHARS final re-derivation (§J + §F-reversed)
- Measured on host against this tree's forms: the all-connected WORKING maximum was 90,025 with marketing (OA form 6,337), the diff tool (725) and the shell cwd arg (+280) in; all three out → measured 82,683. By the vc129 rule: 82,683 + 250 = 82,933 → nearest 50 = 82,950. NovaBrains constant + doc carry both numbers (90,300 superseded). Pins moved: Vc108ToolLoadingFixture V7, Vc124ApkFixture budget leg.

## RP-211-11 — BUDGET_CHARS (permanent) final re-derivation
- Fa6's method, final tree: base measured max 90,947 + §B ride 2,400 + §C ride 1,800 + §D workshop line in its FINAL form 857 (855 + separator; §F's extension of the line removed with §F) + §H's REACTION_PROMPT growth 496 (the reaction guidance rides NovaPermanentBudget's fixed pool — measured on NovaChat.kt: 901 → 1,397) = measured max 96,500. By the rule: 96,500 + 250 = 96,750. NovaPermanentBudget constant + doc carry both numbers (96,650 superseded). Fixture re-pins move with the +100 cap delta (the standing tradition — sub-budgets constant): Vc108PermanentBudgetFixture const pin + fa1 scenario 95,400 → 95,500 + fa1f 97,400 → 97,500 + fa6 workshop term 1,239 → 857; MasterBootFixture pin.

## RP-211-12 — §G REMOVED (owner steer 9, 2026-11-30 21:05 EST)
- §G's A9 catch supervision + A10 wall watch are OUT of the build: NovaWorkServiceDuties loses catchTick/CatchState/catchLine/wallLoopLine/observeWall + the CATCH_KEY/LEGACY_CATCH_KEY state + the contextLines flag legs; NovaWorkService's tick loses the catchTick call; NovaChat.blockerLogHit loses the observeWall feed (restored to its pre-§G form); NovaNotificationListener loses inEnabledListNow + requestRebindNow and its accessGrantedNow stands restored — the file is BYTE-IDENTICAL to the merged-118 base (verified by diff). WorkServiceCatchFixture deleted + de-registered.
- The notification listener's own standing machinery (pre-119) is untouched. The owner's text-catching defect report (2026-11-30 17:20 EST) stays on the device-check list, UNADDRESSED by this build — named plainly in the FREEZE-REPORT.
- §I's migration table is updated accordingly: A9/A10 are REMOVED duties, not migrated ones.

## RP-211-13 — freeze-runner re-pins (vc108 valve/trim + the register carry-forward)
- Vc108ToolLoadingFixture V3: PLANNING's narrowed size 41 → 40 (marketing leaves TOOL_CORE, §J) with the RP-211-8 note appended; the sibling "all 64" name → 63.
- Vc108ToolLoadingFixture trim band: the full OA array at 63 tools measures 89,472 (95,810 − marketing's OA form + comma, 6,338); the band moves at vc129's exact offsets (−624/+176) to 88,848..89,648.
- DISPOSITIONS.md itself: this lane's register now stands as the vc211 APPENDIX to the carried-forward register of record (the vc92 skills dispositions — 250 lines — ride in the same file, as every lane since vc207 has carried them; the lane's first draft stood alone and the Vc92SkillsFixture named the gap).

## RP-211-14 — carried-source count: 379, count unchanged (measured, not derived)
- The presence script's count was first derived as 380 (+4 new files − 3 removed source files); the measured pack carries 379: the pack also carries res/, so §J's ic_tab_marketing.xml removal is a fourth removal. Entry-list delta vs the shipped 118 pack, measured name by name: +NovaInHandFiles.kt +NovaRecentRecord.kt +NovaSourceWork.kt +NovaWorkServiceDuties.kt; −NovaDaemon.kt −NovaMarketing.kt −NovaMarketingDoor.kt −ic_tab_marketing.xml. Nothing else differs.

# APPENDIX — vc212 freeze (v15.5.120 — LOCAL BRAIN OUT; owner order 2026-12-01 05:07 EST: "take out the whole local brain and all models for it and make sure i have no demon")
- This lane's register stands as the vc212 APPENDIX to the carried-forward register of record (the vc92 skills dispositions + the vc207/vc208/vc211 appendices ride in the same file, as every lane since vc207 has carried them).
- Re-pins earned by this lane are registered below as RP-212-N, one per re-pin, each naming its grounds and its measurement.

## RP-212-1 — bridge census of record 95 → 93 (gates/bridge_census.py)
- NovaBridge's localBrainStart + localBrainPoll (the local brain's two bridge doors) are deleted with the local brain (owner order 2026-12-01 05:07 EST). Both stand in the census delta (~/workspace/nova-native/work/bridge-delta.txt lines 23–24), so the census of record drops 95 → 93.
- Mechanism: the standing in-script retirement in gates/bridge_census.py — a VC212_RETIRED list filtered from base+delta with the owner order cited, exactly the vc73 (eb*) / vc89 (shellPriv*) / vc92 (D-7 thirty) / vc94 (Order 12 seven) precedent. The frozen base/delta files themselves are NOT edited. No other expectation is relaxed; the negative checks stand untouched.

## RP-212-2 — §DAEMON-BACK fixture + wiring re-pins (owner order 2026-12-01 05:35 EST)

- tests/fixtures/WorkServiceFixture.kt (vc211 §I's fixture) is REPLACED by
  tests/fixtures/DaemonBackFixture.kt: the same pure-core legs (A2 guard,
  A3 card, A4 rules, A6 loop keeper, A7 fixes) re-pointed from
  NovaWorkServiceDuties to the restored NovaDaemon, the wiring legs
  re-pointed to the 118 forms (ensureDaemon, nova-daemon-tick,
  NovaDaemon.INSTANCE.tick, "daemon" journal sources, "daemon job:"
  lesson key), plus new legs: the 118 state keys stand (daemonGuard.v1 /
  daemonJobCard.v1), the §I-era keys stand as LEGACY adoption keys
  (workGuard.v1 / workJobCard.v1), NovaWorkServiceDuties.kt is absent and
  unreferenced. Grounds: the leg itself — §I reversed whole.
- Any vc211-era fixture pin naming NovaWorkServiceDuties, ensureWorkService,
  the work* state keys, or §I's self-knowledge wording ("Her work service
  and her scheduled work") re-pins to the 118 daemon forms on the same
  grounds when the runners surface it; each is named in the freeze report's
  proof section as it lands.

## RP-212-3 — EmojiMannerFixture H4 re-pin (the local assembly is gone)

- The H4 leg "the teaching rides both assemblies (cloud + local)" read
  REACTION_PROMPT from NovaFallback.kt (the local assembly). NovaFallback
  is deleted whole by the local-brain leg (its verdict of record: entirely
  local-brain). The leg re-pins to the one standing assembly: REACTION_PROMPT
  in NovaChat, riding NovaChat's system assembly. Grounds: the leg itself.

## RP-212-4 — Vc135CoverageFixture LOCAL_SCOPE legs retired

- Section 10's two legs pinned NovaFallback.LOCAL_SCOPE (the coverage
  rule's local-seat twin + its brief line). NovaFallback is deleted whole;
  the legs retire. The "no brevity site edited" leg keeps its two standing
  sites (core B-1 + the format block). The coverage rule's standing form —
  the assemblePrompt legs — is untouched and still pinned. Grounds: the
  local-brain leg.

## RP-212-5 — Vc108ToolLoadingFixture: the LOCAL seat legs

- The fixture pinned the local seat's tool loading across builds. With
  ToolSeat.LOCAL + NovaBrains.localToolDeclarations + NovaFallback deleted:
  the seat map's LOCAL entry is out; the phone_batch core leg, the vc118
  mail leg and the vc128 edit leg drop LOCAL from their seat lists (the
  remaining seats' claims stand byte-identical); the two V5 LOCAL legs
  retire; the whole "local set" section (declarations census, OA budget
  band, NovaFallback wiring legs) retires, its absence pinned by
  LocalBrainAbsenceFixture; the NovaFallback.kt source load is out with
  its only consumers. Grounds: the local-brain leg.

## RP-212-6 — seat-census lists: SubAgentsFixture + McpMarketplaceFixture

- SubAgentsFixture's "PHONE, VOICE, LOCAL, WORKER carry none" and
  McpMarketplaceFixture's 7.5 "no other seat carries them" listed
  ToolSeat.LOCAL; LOCAL leaves both lists, the remaining seats' claims
  unchanged. Grounds: the local-brain leg.

## RP-212-7 — Vc92BehaviourFixture fix10 fallbackPath leg re-pin

- The leg sliced fallbackPath to `private fun ramAskSuffix` (deleted with
  the local brain) and required ≥3 `lead +` legs (the local-answer,
  unavailable and queued settles). The reworked fallbackPath is ONE honest
  cloud-failure settle carrying the same computed lead (undamped =
  brainFailureLine(cloudErr) verbatim — that substance stands byte-exact).
  The slice now ends at the next declaration; the count re-pins to ≥1.
  Grounds: the local-brain leg's fallbackPath rework.

## RP-212-8 — §THINK finishTurn: fold stands, the drain does not (freeze correction)

- The §THINK leg as first landed also drained the owner's thinking
  episodes from `live` inside finishTurn(ownerKey). Vc92BehaviourFixture's
  one-tab contract — of record since vc92 — proves the settled RECORD
  (snapshotEpisodes) is read AFTER finishTurn and must hold the folded
  episode; the drain emptied it (thinking=0). Corrected during this
  freeze: finishTurn folds only (as shipped); leaving the live set stays
  with the terminal append's drainSettledEpisodes, the motion that also
  carries the episode into the record. The duplicate fix stands on the
  atomic mint + the render seam + the self-watch counting the render
  seam. ThinkingSettleFixture's settle section re-pinned to the true
  contract (fold → record holds it folded → drain clears live, sparing
  other owners). Grounds: vc92's record contract, proven in this freeze's
  own runner.

## RP-212-9 — the LOCAL_SCOPE / local-personality twin legs (extended set)

- Vc136KbFixture's miss.local-twin, Vc137IndexesFixture's miss.local-twin
  + wiring.local-twin, and Vc118CreatorFixture's F-C2 legs over
  NovaLocalPersonality.TEXT and NovaFallback.LOCAL_SCOPE pinned the local
  seat's twin texts of rules whose standing forms are the cloud context +
  phone-core (pinned by the adjacent legs in the same fixtures, unchanged).
  The twins retire with the local brain. Vc118CreatorFixture's
  local-personality.md asset-absence leg stands (still true). Grounds:
  the local-brain leg.

## RP-212-10 — Vc92LaneH p17 reader re-pin + Vc137 fixset.6 retirement

- Vc92LaneHFixture's p17.devices-live-read pinned the devices page's
  profile read as NovaFallback.profile(act). The read stands, rewired to
  NovaDeviceProfile.profileJson(act) by the local-brain leg's NovaFallback
  verdict (profile() was a device-profile reader with three outside
  consumers, re-homed — see the freeze report's NovaFallback verdict).
  The needle re-pins to the new reader; the UNREAD marker stands.
- Vc137IndexesFixture's fixset.6-specialist-note counted noteServingLocal
  at the two local-answer sites; both are deleted with the local brain.
  The leg retires. Grounds: the local-brain leg.

## RP-212-11 — presence/absence proof re-pins (the lane's own removals)

- The native-libs section pinned libnova_llama.so + liblitertlm_jni.so as
  shipped == tree; both are deleted by the local-brain/§CLEAN legs. The
  pins flip to ABSENT (APK + tree), in the script's own absence idiom.
- The carried-source count re-derives by measurement: 379 → 371
  (−9: NovaLocalBrain.java, NovaLocalModels.java, NovaLocalPersonality.kt,
  NovaLfm3Router.kt, NovaLfm3Runner.kt, NovaLfm3ToolcallGate.kt,
  NovaFallback.kt, NovaLitertBrain.java, NovaWorkServiceDuties.kt;
  −1: ic_line_phone_down.xml; +2: NovaDaemon.kt back, NovaRestoreAll.kt).
  Measured from the built APK's assets/nova-source.zip.

## RP-212-12 — §DAEMON-MATCH A9 state key (vc212 amendment)

- The daemon's tracking state rides ONE new settings key, TRACK_KEY
  "daemonTrack.v1", in the daemon's own guardState/saveGuard shape (a
  JSON string in NovaStore.settings()). No store schema change, no new
  file. The seen-set is capped at 200 dkeys (the inbox itself caps at
  100) so the track state cannot grow unboundedly.

## RP-212-13 — §DAEMON-MATCH A9 boundary (the watch is named, never driven)

- The daemon reads the auto-reply watch's standing state via
  NovaAutoReply.loadRules().masterOn and NAMES it in the track line; it
  never calls the watch's decide() and never writes its rules or its
  vault journal. The watch's per-message decisions stay in the vault,
  exactly as shipped; the daemon's line is the track, not a second
  decision record. Master default OFF untouched.

## RP-212-14 — §DAEMON-MATCH A10 surfacing road (one voice per goal)

- Due/overdue surfacing rides the STANDING check-in road —
  NovaPresence.collectFollowUps reads NovaDaemon.dueGoalFollowUps beside
  its own sources, and its own goals block now skips goals already
  due/overdue (due <= nowMs) so each goal has ONE voice. Ideas keep
  their existing road unchanged. The daemon's surfaced-set
  (goalDueSurfaced, id → dueAt) prevents re-journalling the same due
  goal every tick while the check-in set is computed fresh.

## RP-212-15 — §DAEMON-MATCH fixture re-pin (DaemonBackFixture header)

- DaemonBackFixture's EMBEDDED MATCH header named "tracking messages
  and goals" as an unpinned gap; the amendment closes the gap, so the
  header now points at DaemonMatchFixture (the legs that pin A9/A10)
  and DaemonBackFixture gains two source legs (the tick drives
  trackTick; TRACK_KEY stands). No DaemonBack leg was removed or
  weakened.

## RP-212-16 — §OOM fix shape (streaming, not refusal)

- Every fix STREAMS (chunked digest / copy / zip-to-file) rather than
  bounding by refusal, except where a feature's contract already
  carries a ceiling — the import pick's 20 MB ceiling stands, now
  enforced WHILE reading instead of after a whole read.
  NovaArchive.Publisher gains a default publishFile (bytes behaviour
  for small bodies and test doubles); MediaStorePublisher overrides it
  to stream from disk. NovaDeliver.receiptFromReadBack (bytes form)
  stands unchanged for its existing callers/fixtures; the production
  publisher mints through the new receiptFromReadBackDigest.

## RP-212-17 — §OOM fenced road, named not fixed

- The one remaining whole-body road of the fingerprint class —
  NovaSelfEvolveDoor's verifyReturn holding a returned APK whole
  (apkFile.readBytes(), with NovaSelfEvolve.signerCertSha256 /
  sha256Hex over the bytes) — stands inside the fence files
  (NovaSelfEvolve.kt / NovaSelfEvolveDoor.kt), which this amendment
  holds byte-identical by its hard-out rule. It is not on the crash
  window's roads (it runs only on a self-evolve return verdict, a
  PC-form road by the owner's pivot). Its streaming fix belongs to the
  gates step, not this lane.


# vc213 APPENDIX — §UPLOAD / §MENU / §ICONS lane register (RP-213-1…8)

- RP-213-1 — THE OWNER'S CORRECTION (2026-12-01 09:53 EST): the six-road
  classification table in the lane's dispatch was the PARENT's design, not the
  owner's. Struck on his word ("stop shaping my app your way"). §UPLOAD is
  rebuilt on his sentence alone — "upload what you pick, and she files each
  piece to its home": each piece files to the home it ALREADY HAS in her
  shipped layout (her data stores, her vault, her carried-source store, her
  in-hand holding). Specifically struck: the parent's line "her source → her
  workshop intake, never her data" — her source's home is her source store and
  it files there like anything that is hers. No new intake folders, no new
  routing categories. The guards that survive are his own settled law, not
  shaping: nothing RUNS or INSTALLS from an upload (RUN stays on his separate
  word), and a whole-store replace goes only through §RESTORE's own confirm
  because that confirm is his.
- RP-213-7 — §MENU (owner order 2026-12-01 10:01 EST): the three-line
  panel button is removed wherever it stood as a panel opener. Source
  check: exactly ONE such button exists — NovaMainActivity's header
  menuBtn (dots-and-lines glyph ic_panel_dots_lines, "☰" fallback,
  "Toggle left panel"), whose single listener toggled the left dock on
  chat and openPanel() elsewhere — panel work only, nothing else rides
  it, so nothing else comes down. In the source it stands at the
  header's LEFT (he said top right — his phone is the verdict on look;
  it is the only three-line panel opener in her screens either way).
  The panel stands whole; his side pull (vc205's rightward swipe,
  NovaPanelLogic.panelOpenSwipe → openPanel) is untouched and is now
  the one way in. The ic_panel_dots_lines drawable stays in res as an
  unreferenced asset (asset count unchanged at 254).
- RP-213-8 — §ICONS (owner orders 2026-12-01 10:01–10:02 EST): named
  from source before moving — SHARE: the header's Open button
  (ic_line_open, "the share (Open) button" in the source's own words),
  opening NovaChatExport's menu; GROUP: the labelled "Group" tab beside
  it, toggling the group sheet; MESSAGE: the Sister icon (ic_tab_chat
  message glyph + live dot), toggling the Sister panel; SPEAKER: no
  standalone header icon exists — the speaker already lives as rows
  inside the share menu (read-aloud + §TALK talk-back, NovaMessageRead).
  Applied to the row where they stand together: the Group tab and the
  Sister icon leave the header; Group and Message rows join the share
  menu beside the speaker rows, wired to new toggle doors that carry
  the removed icons' exact toggles. The Review (shield) icon was not
  named in his sentence and stays where it stands. No function removed.
- RP-213-2 — §RESTORE handoff seam: the upload door hands a picked Everything
  export to the restore road through one new internal entry
  (NovaRestoreAll.armFromHeld) that runs the SAME inspect and arms the SAME
  pending state the shipped pick path arms. §RESTORE's behaviour, confirm,
  and status lines are unchanged — the seam adds a second way to reach the
  armed state from a file already held, nothing more.
- RP-213-3 — Uploaded vault notes file into the vault's "library" folder
  under ledger "cabinetLibrary" with source "owner:upload-door" — the
  standing convention by which the cabinet index knows his hand (any
  "owner:" source), so an uploaded note stands as HIS entry, un-cullable,
  beside his cabinet-door entries. No new folder: a new folder would be
  filed but indexed nowhere.
- RP-213-5 — THE OWNER'S OWN ROUTING (2026-12-01 09:54 EST, his words:
  "Her source → her workshop intake, and data — change it this way"):
  supersedes RP-213-1's source line and the interim steer. A picked piece
  that is HER SOURCE files to her workshop intake (the §D source workshop's
  intake side — a holding folder beside the work copy in her Linux home,
  ~/nova-source-intake; the destination is his order, the folder is just
  where the workshop takes things in). A picked piece that is DATA files to
  her data (her data stores). Everything else stands on his sentence
  (RP-213-1): the home it already has; undecidable → in-hand; nothing
  runs/installs; whole-store replace only through §RESTORE's confirm.
- RP-213-6 — THE OWNER'S WIDENING (2026-12-01 09:55 EST, his words: "I can
  upload whatever pieces I want it will take it ok and install it ok —
  that's how I want my app"): supersedes the no-install guard in RP-213-1
  and strikes RP-213-4. The door takes WHATEVER he picks — no refusals by
  kind; every whole piece is taken and installed to its home. An uploaded
  APP PACKAGE installs for real through Android's system installer (the
  standing road: package checked, staged as exports/nova-install.apk
  behind her file provider, ACTION_VIEW handed to the system — his
  confirm is the system dialog). His pick + the door's filing/install IS
  his word for that piece; the three-levels RUN rule no longer guards
  this door (it stands untouched for things she pulls on her own —
  repos, links). The only refusals left are BROKEN files: a corrupt or
  unreadable file, and a zip carrying a path that escapes her tree
  (it cannot be installed safely) — plain line, zero writes, the rest
  still file.
- RP-213-4 — STRUCK by RP-213-6. (Was: an .apk pick's home is her
  in-hand holding.) An .apk pick's existing home is her in-hand holding (the
  attachments store every picked file already lands in, registered in the
  cabinet's in-hand registry). No new destination is invented for it; the
  status names it as an app package, held — never installed, never run
  (his law, RP-213-1).

APPENDIX — vc214 (§SEARCH-ORDER, 2026-12-01). The owner's search
order in his words (2026-12-01 13:18 EST): "It needs to work the
right way in order so she can search — should search files then
websites, all google, openai, github, YouTube and take then know
then proceed the next step." Confirmed by his tap + typed order
"Build the search order into 122" (13:20 EST). His three accepted
additions (13:24 EST, "Do it ur way"): the stop rule, the scale
rule, model answers labelled. The Turn Gate is untouched; the
repo law, the whole-video YouTube road and the cross-check stand
whole inside the sweep.

- RP-214-1 — BUDGET RE-DERIVATION (vc129 rule). §SEARCH-ORDER's
  standing discipline block joins NovaContext's permanent part —
  1,595 decoded chars including its 2-char separator, measured
  on this tree. Fa6's all-caps proxy (Vc108PermanentBudgetFixture)
  carries it as an explicit term like the vc211 rides: measured
  max 96,500 + 1,595 = 98,095; 98,095 + 250 = 98,345 → 98,350.
  BUDGET_CHARS 96,750 → 98,350 (NovaPermanentBudget.kt, with the
  derivation written into its doc in the house style);
  MasterBootFixture's budget leg re-pinned to match
  ("budget.re-derived-98350 (RP-214-1, vc214)") and its header
  line corrected to name the current derivation.
- RP-214-2 — FA1/FA1F SCENARIO RE-PINS (the scenarios' own
  tradition: their inputs move with the cap so the sub-budget
  and the demotion set stand). With the cap +1,600 (RP-214-1):
  fa1 nonDemotable 84,800 → 86,400 / total 99,800 → 101,400
  (sub-budget 11,950 kept; same 4,300 demoted — all 30 goals,
  then m2..m14; resulting total 97,100). fa1f nonDemotable
  93,500 → 95,100 / total 103,500 → 105,100 (sub-budget 3,250
  kept, below the 4,000 floor; same 60-oldest demotion to the
  floor; resulting total 99,100). Reasons written at both sites
  in the fixtures' running re-pin style. No production
  behaviour changed by this entry — the demotion machinery is
  untouched; only the scenarios' pinned inputs follow the cap,
  exactly as at RP-210-1, RP-210-9 and RP-211-11.
- RP-214-3 — THE OPENAI STOP'S HONEST FORM (recorded, no re-pin).
  The sweep's OpenAI stop is wired from machinery she truly has:
  the seat openai/gpt-6-sol ("GPT-6 Sol") in her main router
  chain (NovaBrains.pickDefaultChain(Pick.MAIN)) over the one
  router road. The stop asks that model as a knowledge source;
  its return is a MODEL ANSWER — its own source kind at the
  distill (NovaStudyRoads.Source.modelAnswer) — and the
  cross-check never counts a model answer as a primary source:
  it cannot ride alone, cannot count toward two agreeing
  sources, and never breaks a real fight into a ride
  (SearchOrderFixture, four cross-check cases). The direct
  OpenAI provider door removed at vc130 is NOT restored and
  nothing is dressed as a web result. SearchOrderFixture also
  pins the seat's presence in the shipped chain so the stop
  cannot silently unwire.

## RP-214-A APPENDIX — the vc214 AMENDMENT (§STEPS + §CABINET-ORDER)

Carried from the vc214 register whole; the amendment's own
dispositions append here. Stamps stay 214 / 15.5.122. NO BAKE.

- RP-214-A1 — §STEPS, THE RAIL'S PLACEMENT + GOVERNING RULE
  (owner words, 2026-12-01: placement 14:22 EST "This goes
  inside the chat"; governing rule 14:32 EST: "It does
  disappear cuz u have toggle to show live or not"). The rail
  renders inside the chat transcript: live, as the chat list's
  STEPS tail item (NovaChatListModel Kind.STEPS, tag 0x0B,
  taking the WORKING slot); settled, as the turn's own
  message-row rendering from its persisted episodes
  (NovaMainActivity.messageView, above her closing words —
  the vc75 placement). The toggle governs both: ON stands
  them, OFF removes them at any moment, mid-job included.
  This supersedes the 14:22 refinement (thought stays) and
  the 14:24 correction (rail clears at settle) as the
  governing reading; OWNER RIDER 2 (2026-11-22) stands
  wherever the switch is OFF. Input.stepsVersion is appended
  LAST with a default (ScrollStageBFixture's positional
  construction keeps its shape).
- RP-214-A2 — §STEPS, THE QUIET DEFAULT (recorded plainly).
  NovaPhoneHands.savedLive() defaults FALSE (key absence =
  never chosen) — the shipped standing default of the manner
  setting, NOT changed by this amendment. Consequence: until
  he flips "Show her work live" (under the chat bar, or its
  Settings home), no rail stands. The flip is one tap and the
  setting is the standing one; changing the shipped default
  was not ordered and is not done.
- RP-214-A3 — §STEPS, THE THOUGHT'S BREAKDOWN IS THE FULL
  PLAN (owner addition, 2026-12-01 14:26 EST: "The thought
  should tell u what its about to do.. show everything").
  thoughtPlanLines returns the thinking record's sentences
  ALL, in order — deliberately NOT thinkingBulletItems'
  ≤3-bullet summary spread. The summary spread stands
  untouched for its own surface (the settled message's
  thinking display machinery); the two surfaces are named
  apart wherever they are described.
- RP-214-A4 — §STEPS, LINE RANGES ARE THE RECORD'S OWN
  (honesty pin). Her reads are byte-offset windows; no branch
  records a line range today. railRangeOf forms ", lines A
  to B" only from a step record carrying that form. Nothing
  was invented, and no read machinery was widened — widening
  her reads to line ranges is a separate word, not this leg.
- RP-214-A5 — §STEPS, THE DOING-LINE'S DRESS vs THE
  STEP-LIST PANEL (scope pin). NovaUnderLogo.doingLineDress
  (bubble=false, dot=true) governs the under-logo doing-line
  only. The BUBBLE_* consts stand: the step-list panel
  (2026-11-29 lane) keeps its card. Two surfaces, named
  apart; the panel was not ordered changed and is not.
- RP-214-A6 — §CABINET-ORDER, PRESENTATION ONLY (owner order
  2026-12-01 14:35 EST: "it should start uptop first").
  NovaCabinetHome.newestFirst (created-descending, stable on
  ties) is applied at NovaCabinetPage.renderSection only.
  nodesOf, the index file and every record on disk are
  untouched; renderHome's section board is untouched.
  Rollback saves and the cabinet scan were verified
  already-newest-first in source and left untouched.
- RP-214-A7 — PRESENCE-ABSENCE, THE vc194 REFERENCE TREE
  (environment note, no re-pin). The proof script's restored-
  set leg compares against ~/workspace/nova-vc194/tree, whose
  tree/ directory no longer exists on this machine (freed as
  a spent lane's regenerable output before this amendment;
  the vc214 freeze itself passed the leg whole while the
  tree stood). The leg's two flagged entries
  (assets/nova-skills-index.json, assets/model-catalogs.json)
  and the whole assets tree are byte-identical between the
  amended tree and the frozen vc214 base (diff -rq clean),
  and every other presence+absence leg passes. Recorded
  plainly; the amendment does not touch the restored set.

## RP-215 APPENDIX — vc215 / v15.5.123 (§STEPS-VSCODE + §ICON)
Opened 2026-12-01 (freeze lane). Entries appended per leg as the
work lands; the verdict reads from FREEZE-REPORT.md beside this file.

## RP-216 APPENDIX — vc216 / v15.5.124 (§CHAIN-RESTORE + §STOP-FIX)
Opened 2026-12-01 (freeze lane). Entries appended per leg as the
work lands; the verdict reads from FREEZE-REPORT.md beside this file.
- RP-216-1 — §CHAIN-RESTORE, THE REPAIR HOME (owner order,
  2026-12-01 21:24 EST: "Restore the full chain in the next
  build"). The standing migrations (migrateToSections /
  migrateToMainPicks) are run-once and flag-gated — a repair
  inside them could never fire on his phone — so the repair
  lives in the READ DOOR: NovaBrains.chainForRead (the pure
  decision behind pickChain) treats a stored MAIN chain at
  exactly one entry as collapsed and serves
  pickDefaultChain(MAIN) — the chain of record AS IT STANDS
  (Ember-headed since his 2026-11-24 router fix; the freeze
  brief's GLM-headed list was stale and no id list is
  hard-coded). 2+ entries return verbatim (owner-variable,
  his 2026-11-22 ruling, stands); VIDEO / IMAGE / AUDIO
  untouched at any length; the NovaStore first-open seed
  untouched; a read never rewrites the store — the next
  standing write (a seat promotion in the new dropdown, a
  Settings save) persists the restored chain whole.
- RP-216-2 — §STOP-FIX (a), THE STOP WIRING. NovaChat's
  phone_hands dispatch was the one automation call without
  the standing automationStop(ctx) door (Build 87 Part 2);
  it now passes stopRequested = automationStop(ctx) into
  runPhoneHandsTool, threaded to runDriveLoop and
  execTapLike. The loop checks driveStopped at every step
  boundary — loop top (before the read), after the brain's
  decision (before the touch), and after the touch lands —
  plus a top-of-tool check for the atomic actions. A stopped
  drive returns driveStopLine: plain that it stood down on
  his stop and nothing further was touched. NovaSelfDrive
  is byte-identical to the base — its road already had the
  stop and is not disturbed.
- RP-216-3 — §STOP-FIX (b), GESTURE CONFIRMATION.
  dispatchGesture exists at exactly two sites in the tree —
  NovaAccessibilityService.tap / swipe — both were
  (g, null, null). Both now route through
  dispatchGestureConfirmed: a real GestureResultCallback
  and a bounded wait (stroke duration + 2.5s, clamped
  1–5s) before the boolean returns, so the boolean means
  Android CONFIRMED completion and no two gestures overlap
  (the wait is the lock). Cancelled / interrupted /
  timed-out / refused all return false into the callers'
  standing "did not land" lines. Every road that taps
  through the service (phone hands, browser job, self
  drive) gains the confirmation with no caller change.
- RP-216-4 — §STOP-FIX (c), THE INTERRUPT HALT.
  onInterrupt (was an empty body) sets the service's
  volatile interruptHalt and releases any in-flight gesture
  latch as CANCELLED. The gesture wait polls the flag in
  25 ms slices and consumes it; the drive loop checks +
  consumes it (consumeInterruptHalt) at the same boundaries
  as the stop hook, and consumes any stale halt at drive
  entry so a dead run's interrupt can never stand a new
  run down.
- RP-216-5 — §STOP-FIX (d)+(e), NO-PROGRESS + TIME BOUNDS.
  driveSigOf (a pure signature over the step's fresh
  fields) feeds driveNoProgress: an acted step whose screen
  is unchanged increments a streak; at 2 the drive stands
  down with a no-progress BLOCKED line rather than
  repeating itself. DRIVE_MAX_MS = 600,000 stands beside
  MAX_DRIVE_STEPS = 12; driveExpired is checked at the loop
  top and expiry returns its own BLOCKED line. The
  NovaScreenKnowledge machinery is untouched — the
  signature seam is local to the loop so the check stands
  on every step, package known or not.
- RP-216-6 — §STOP-FIX (f), CANCELLABLE APPROVALS — LANDED
  THROUGH THE STANDING SEAM. NovaGate.awaitApproval
  already accepts stopRequested (vc111: the wait races the
  flag, withdraws the ask, returns DENY_STOPPED, whose
  refusalText already speaks it plainly). The hands path's
  gateRefusal called it without the hook; it now passes
  the hook through. NovaGate.kt is byte-identical to the
  base — the gate was threaded, never rebuilt.

## RP-216-A APPENDIX — vc216 AMENDMENT (§HOME-GATE)
Opened 2026-12-01 (freeze-amendment lane). Entries appended as
the work lands; the verdict reads from
FREEZE-REPORT-AMENDMENT.md beside this file.
- RP-216-A1 — §HOME-GATE, THE GATE'S HOME (scope pin).
  The WORKING item's emission reads only input.turnLive in
  the model (the THINKING item is never emitted; the STEPS
  leg reads stepsVersion). The gate therefore stands at the
  activity's input door — chatModelInput passes
  `turnLive = turnLive && NovaPhoneHands.savedLive()` — the
  same door and the same live read that already gate
  stepsVersion in the same function. No model code changes;
  NovaChatListModel carries a comment naming the gate so its
  WORKING-branch text cannot mislead the next reader.
- RP-216-A2 — THE XOR IS ONE READ (owner ruling
  2026-12-01 21:49 EST). The chat's working surface (WORKING
  emission, gated savedLive) and the up-top zone drive
  (gated !savedLive, vc215) read the same switch live on the
  same render/tick paths: the two homes can never stand
  together, and a mid-job flip moves the live surface on the
  standing flip path (refreshWorkLiveRow → renderChatNow →
  chatModelInput). No parallel machinery was built.
- RP-216-A3 — THE SETTLED RECORD STANDS (scope pin). The
  gate reaches only the LIVE working line. Her answer, the
  settled rail on the turn's message row (its own standing
  savedLive fold in messageVersion/messageView), the toggle
  row, SelfDrive, NovaGate and the locks are untouched —
  NovaSelfDrive.kt, NovaGate.kt, NovaPhoneHands.kt,
  NovaBrains.kt, NovaChat.kt and
  NovaAccessibilityService.java are byte-identical to the
  frozen vc216 base (§CHAIN-RESTORE + §STOP-FIX undisturbed;
  StopFixFixture re-ran ALL PASS on the amended tree).
- RP-216-A4 — STORAGE, THE LANE'S OWN HOUSEKEEPING
  (environment note, no source touched). The workshop's
  write quota (device shows ~42 GB free; the quota is
  smaller) blocked first the tree copy (rsync's write of
  the 403 MB linux-payload.zip failed with EDQUOT; cp
  carried the same file fine — the copy was made with cp)
  and then the proof build twice (aapt2 link, then APK
  packaging). Room was made by freeing REGENERABLE
  proof/build output only: the frozen vc216 lane's
  tree/build + tree/build-out, and the spent vc215 +
  vc214-amend lanes' tree/build + tree/build-out (~3.9 GB
  total). Every source tree, report, register and delivered
  file stands untouched; each freed output regenerates by
  re-running its lane's proof build.

## RP-216-O APPENDIX — vc216 amendment 3 (§OVERLAY + §TOP-BUBBLE)
Opened 2026-12-01 (freeze lane). Entries appended per leg as the
work lands; the verdict reads from FREEZE-REPORT-OVERLAY.md
beside this file.
- RP-216-O1 — §OVERLAY + §TOP-BUBBLE, LANE BLOCKED ON DISK
  QUOTA BEFORE THE COPY (environment, no cut made). The tree
  copy from the frozen vc216 base died three times on
  project/assets/linux-payload.zip ("Disk quota exceeded
  (122)"); a 100 MB fallocate probe in this lane fails —
  headroom is under 100 MB while the sibling amendment lanes
  hold ~4.5 GB of trees + build outputs. Nothing of any
  sibling's, the base's, or any delivered file was touched.
  Precedent: the vc212 amendment froze BLOCKED solely on
  EDQUOT and a finisher lane completed its proof road once
  room stood. This lane's study is COMPLETE and its cuts are
  designed to the line (FREEZE-REPORT-OVERLAY.md, Source
  study); the fixture is staged at
  scratch/OverlayFixture.kt.draft. A finisher needs ~460 MB
  for the copy plus ~2 GB across the proof build.
- RP-216-O2 — §OVERLAY, THE DESIGN OF RECORD (from the
  study; no code cut yet). The bar leaves the column's flow
  for a root seat added after the column and before the
  overlay host (every later root child's shipped order
  preserved; the drawer still covers the bar); a spacer at
  the bar's old column slot is driven from
  applyChatHostBound — 0 on chat, the bar's measured height
  elsewhere, so off-chat faces are pixel-identical. The
  thread rises to the screen top on chat; the shipped 190dp
  threadHost scrim (unchanged) fades behind the floated
  mark; the list's resting clearance grows by the new
  chatOverlayInset() seam (sysTopInset + dp(84)) at the two
  resting writers and inside the band term — the pinned
  literal "chatTopInset() + band" and chatTopInset() itself
  stand verbatim. Seats verified unmoved: the zone seat
  ("84 + NovaUnderLogo.GAP_DP" ×2 — no third occurrence may
  be written), the chat-menu card seat (inset + dp(84)).
- RP-216-O3 — §TOP-BUBBLE, THE DESIGN OF RECORD (from the
  study; no code cut yet). doingLineDress() flips to
  bubble=true — the owner's word 2026-12-01 21:45 EST
  supersedes his 14:21 "no bubble" word and restores the
  STEP-LINE LAW's bubble dress (2026-11-22) for the TOP
  HOME only; the chat rail's no-bubble form is
  NovaStepsView.railSpec, a different surface, untouched.
  The dress is APPLIED at the zone's build site from the
  seam (today the seam is comment-only and the zone is
  built bare): NovaUi.rounded(surfaceAlt, BUBBLE_RADIUS_DP,
  hairline) + padding (BUBBLE_PAD_H_DP, BUBBLE_PAD_V_DP) —
  the step-list panel's own construction. The bubble's
  lifecycle is the zone's (stands while she works with the
  toggle OFF, goes with the job); the band + step-list
  seats read zone.height measured, so the taller zone
  flows into both reservations with no re-derived constant.
- RP-216-O4 — §OVERLAY, THE SPACER'S GONE-BAR CORNER
  (finisher refinement of RP-216-O2, named). The design
  drives the header spacer from applyChatHostBound — 0 on
  chat, the bar's measured height elsewhere. On the chats
  screen the bar itself stands GONE (NovaFaceLogic
  .topBarVisible), and a GONE view's measured height is
  its last laid-out height, not 0 — driving the spacer
  from it there would open a bar-height gap the shipped
  flow never had (a gone bar took no column space). The
  drive therefore reads: 0 on chat OR while the bar is
  not VISIBLE, else topBar.height. The design's intent —
  off-chat faces pixel-identical to shipped — governs
  the corner; on every screen where the bar stands, the
  drive is the design's, verbatim.
- RP-216-O5 — StepsRailFixture, GATE-EXPECTATION
  CORRECTION (the dress pin). rail.doingline-bare-with-
  dot pinned doingLineDress as (bubble = false) — the
  form the owner's §TOP-BUBBLE word (2026-12-01 21:45
  EST) superseded in this same amendment. Re-pinned in
  place to rail.doingline-bubble-with-dot (bubble &&
  dot), the correction commented in the fixture's own
  house style and its one downstream comment (the
  spinner leg's aside) made true. No other fixture leg
  in any runner pinned the bare dress or the bar's
  column seat — the lane runner's only failure before
  the correction was this leg, and StepsVscodeFixture's
  NovaMainActivity legs (band literal, zone gate,
  "84 + GAP" ×2, spinner strings) all stand unamended.
- RP-216-O6 — FINISHER ENVIRONMENT (execution record).
  Copy by cp per top-level entry (rsync died on quota
  in the first lane; cp succeeded for the home-gate
  lane), excluding build/ + build-out/ (absent in the
  base) and the base's nested tree/ vc214 snapshot
  (458 MB of stale copy the base carries inside itself;
  build.sh never reads it — PROJ is $TREE/project — and
  no fixture reads it; excluded from the copy, NOT a
  delta). The fence's INDEXES-SHA256-TABLE-FREEZE.txt
  was staged at this lane's root from the frozen vc216
  lane dir (byte-identical to the amend lane's copy) —
  the extended runner's bytes.table-present leg reads
  it from the lane root; an environment file, outside
  the tree. The §LOOP-RECOVERY sibling had not completed
  at finisher start (verdict pending in its report), so
  none of its files were freed or touched. After the
  proof road, this lane's own regenerable outputs were
  cleaned (tree/build/, tree/build-out/, the build-
  staged project/assets/linux-payload.zip — verified at
  its pin during the proof; the frozen base stands
  without it in the same way), returning ~1.4 GB to the
  pool for the combine.

## RP-216-L APPENDIX — vc216 amendment 2 (§LOOP-RECOVERY)
Appended 2026-12-01 (freeze lane, amendment 2). The base
register above (RP-216-1 … RP-216-6) is carried verbatim from
the frozen vc216 lane; this amendment's entries follow.

- RP-216-L1 — THE MEASURE (design pin). Progress is a property
  of the WORLD's footprint (target-file hashes; the screen
  signature), never of the paperwork (result bytes, error
  wording). Error-identity movement is a fallback for the
  unmeasurable case only, and is named as such wherever it
  runs. The owner's sentence — "measure PROGRESS, not just
  repetition" — as a build rule.
- RP-216-L2 — THE BUDGET NEVER REFILLS (owner addition,
  2026-12-01 22:01 EST; his reason, quoted: otherwise Nova
  could loop indefinitely by switching between different
  failing methods). MAX_RECOVERY_PIVOTS = 1 per turn,
  compile-time, no runtime door. Progress resets streaks,
  never the budget.
- RP-216-L3 — THE DIRECTIVE IS THE OWNER'S TEXT (owner order,
  2026-12-01 21:59 EST): injected verbatim as a code-attached
  note in the rewindNote mould; the note's frame is code's,
  the directive's words are his, unedited.
- RP-216-L4 — WALLS AND REFUSALS ARE NOT ATTEMPTS (scope pin).
  Wall-classified results belong to the wall seam; refusals
  are calls that never ran. Neither advances nor resets a
  recovery streak.
- RP-216-L5 — THE TRACKER NEVER REWINDS (design pin). The
  recovery record stands outside the Guard's rollbackTo: the
  attempts happened in the world; un-seeing them would let a
  rewind launder a streak.
- RP-216-L6 — STATE MEASUREMENT, HONEST EDGES (named limits).
  (i) A shell command that cds away from her home can defeat
  path resolution → failure-identity fallback. (ii) Files over
  8 MB fingerprint as length+mtime. (iii) The hands signature
  is the normalized whole result, a proxy for the screen.
  (iv) The MAIN turn loop only; worker/background loops keep
  their own caps and the harness.
- RP-216-L7 — THE PAYLOAD STAGING (environment note, no
  re-pin). The frozen base tree as copied to this lane no
  longer carried project/assets/linux-payload.zip (421 MB;
  swept from the frozen trees in a storage cleanup after the
  vc216 freeze — the vc216 lane's own PA log records it
  present in its proof APK). This lane restored the file
  from the delivered 123 APK (~/workspace/your_files/
  Nova-v15.5.123-baked.apk), verified byte-identical to the
  pin of record (sha256 2ebe7554…). It is an asset the base
  always carried, NOT a lane delta; the combination/bake
  road must stage it the same way or the baked APK ships
  without her Linux payload.

## RP-216-C APPENDIX — vc216 COMBINED (the combine of the three frozen amendments)
Opened 2026-12-02 (combine lane). This register is the vc216 base
register + the RP-216-A (§HOME-GATE), RP-216-O (§OVERLAY +
§TOP-BUBBLE) and RP-216-L (§LOOP-RECOVERY) appendices carried
whole. The combine verdict reads from FREEZE-REPORT-COMBINED.md
beside this file.
- RP-216-C1 — THE COMBINE (scope pin). The combined tree is the
  frozen vc216 base + the three amendment deltas applied
  file-by-file; NovaMainActivity.kt is the one overlap
  (§HOME-GATE's chatModelInput gate + §OVERLAY's bar/spacer/inset
  construction at disjoint seats, patch-merged and cross-verified
  both ways). project/assets/linux-payload.zip is staged at its
  pin per RP-216-L7 (sha256 2ebe7554…). No other file moves.

---

# FINAL CUTS appendix (this lane: §LEARN-LOOP + §STEPS-INFORMATION on the combined tree)

Appended by the nova-vc216-final lane. §LEARN-LOOP entries cite the
vc217 charter (~/workspace/nova-vc217/CHARTER.md); §STEPS-INFORMATION
entries cite the RP-216-I register (~/workspace/nova-vc216-info/
DISPOSITIONS.md) and its DESIGN.md.

## §LEARN-LOOP — FINAL CUT 1 (worker register, 2026-12-01)

Implemented exactly on the charter; the owner's four open
questions settled on the charter's recommendations (Q1 explicit
signals only, Q2 cap 3 lessons / ~600 chars, Q3 supersede-mark
only, Q4 no re-keying). Proof build exit 0 (BUILD OK vc=216
vn=15.5.124, bridge census PASS); LearnLoopFixture 75 passed,
0 failed; LearningLawFixture 20/0, DaemonBackFixture 49/0,
LoopRecoveryFixture ALL PASS, Vc108PermanentBudgetFixture 54/0
re-run green on this tree. Delta vs the combined tree: exactly
NovaLearning.kt, NovaDaemon.kt, NovaChat.kt (one line) and the
new tests/fixtures/LearnLoopFixture.kt.

- RP-216-FL1 — THE CODEC'S VERIFIED LINE (charter §2.1-5).
  bodyOf always writes `Verified: verified|unverified` from
  the caller's evidence; parseLesson reads absent as
  unverified (every legacy on-device lesson reads honestly).
  recordLesson gains `verified: Boolean = false` as its LAST
  parameter — the only default is the honest one, and the
  position keeps every standing positional caller (the
  LearningLawFixture form included) source-true. closeJob
  gains `outcomeVerified: Boolean = false` after outcomeCause;
  StepFact gains tried / happened / verified, appended after
  snapshotId with behaviour-preserving defaults (blank tried
  keeps the standing "step <point>" form). Standing callers
  (build loop, diagnosis, drive, doc-rewrite) file unverified
  from this build — their checkpoint steering does not
  consult the flag; only the chat road's rendering and the
  consolidation outdated leg do.
- RP-216-FL2 — THE STEP RECORD (charter §2.1-1). The card
  carries `stepRecords`: one classified entry per tool
  outcome, written by observeToolOutcome through the pure
  seam NovaDaemon.stepRecordOf — target/method keyed by
  NovaLoopRecovery.targetKeyOf/methodKeyOf (NovaLoopRecovery
  itself byte-untouched), failure named by CLASS through
  failureKindOf → NovaLoopHarness.failureKind → outcomeOk,
  walls (NovaTurnWall.kindFor) and refusals
  (NovaLoopHarness.isRefusal) recording NOTHING. To key the
  record, observeToolOutcome gains `argsJson: String = ""`
  and NovaChat's standing call site passes call.argsJson —
  the cut's only NovaChat line; the before-task check still
  needs no NovaChat surgery (it hooks ensureCardForTurn in
  the daemon, as reconned). StepFacts group the records by
  structured prefix, last record deciding the verdict;
  failures file verified by their classification with cause
  HERS (the build loop's standing precedent); a success is
  verified when the checked discipline ran over it (a later
  outcome observed, or the card checked at the settle —
  finishTurnCard's completeHeldCheck) or its road settled
  with no later failure on the prefix. Take-aways name
  tool/target/method/failure-class only; the builder writes
  no `Amends:` line (fixture leg 4 scans every written file).
- RP-216-FL3 — THE OUTCOME NODE (§2.1-3). Its take-away is
  built from the card's real route (steps done on success,
  walls on failure); the standing template remains verbatim
  as the floor when the record is thin. Outcome verification:
  success = the card stands checked at the settle; failure =
  a verified BAD step fact stands in the record.
- RP-216-FL4 — THE Q1 GATE, EXACT IMPLEMENTED CONDITIONS
  (§2.1-4 + §5-Q1). The filer fires at the settle when ANY
  leg fired: (a) standing-failed-card + redirect — the
  previous turn's card settled failed on a task sharing ≥2
  words (the daemon's standing words() overlap) with this
  turn's job text (the volatile lastFailedJobText is the
  standing failed card at this process's grain; cards are
  per-turn state), AND his message carries a redirect marker
  from the fixed list (instead / different way / another way
  / try a different / do it different); (b) rewrite door —
  the NovaDocRewrite journal's count of learning-correction
  + owner-word entries grew between card open (stashed as
  rewriteAtOpen) and the settle; (c) text-marker — his
  message carries a marker from the fixed list (wrong / not
  that / do it this way / that's not / that is not / don't
  do it / do not do it / stop doing / i said / no — / no,)
  AND a standing task exists (the check found this task's
  lessons, or leg (a)'s failed card stands). Legs (a)/(c)
  are the pure seam NovaDaemon.correctionGate, read at card
  open onto the card (corrGate). Never tone; no leg → no
  filing, and the turn's lessons stay OUTCOME grade. A fired
  gate files ONE Grade.CORRECTION lesson (verdict GOOD,
  verified — his word is the evidence) through recordLesson.
- RP-216-FL5 — THE CHECK + THE RENDER (§2.0/§2.2/§2.3).
  Pure seams extracted (LoopRecovery precedent):
  NovaDaemon.retrieveSteering (candidates = jobKey ∪
  signature ∪ ≥2-word matches; lessonsFor's split and rank;
  ADAPTATION demotion — a BAD lesson whose (tool, target)
  has a newer VERIFIED GOOD, any method, drops to the
  non-steering bucket without a supersede mark, so leg 1's
  day-three holds even across jobKeys) and
  NovaDaemon.steeringLines (corrections first as "His
  correction stands:", GOOD as METHOD lines with
  NovaLearning.methodCounts-derived counts, BAD as AVOID
  lines naming the target; unverified render NO line, only
  the kept count; caps STEERING_MAX_LESSONS = 3 and
  STEERING_MAX_CHARS = 600, the kept-count line riding
  inside the char cap). NovaLearning.prefixOf / prefixLine /
  methodCounts are the codec-side seams (landed = GOOD
  standing + superseded history; failed = BAD hers/road;
  environment never counts). The live check runs at
  ensureCardForTurn (jobKey + words roads; journalled in
  checkpoint's form), stashes ids + kept counts on the card,
  and contextLines refreshes the signature road when the
  step record has grown (steerAtSteps). contextLines'
  unranked firstOrNull lesson leg is REPLACED whole.
  Use-lines join finishJob's job-finish journal line for
  the stashed set (refinement 6).
- RP-216-FL6 — CONSOLIDATION (§2.4). Pure seam
  NovaDaemon.consolidationPlan + consolidationDue; the live
  pass rides NovaDaemon.tick behind the daily gate
  (CONSOLIDATION_DAY_KEY in the TRACK_KEY state; the day is
  claimed even on a failed pass). Grouping key =
  (signature-or-jobKey, verdict, normalised take-away);
  newest stands; outdated = standing GOOD with ≥2 newer
  VERIFIED BAD (hers/road) on its key. Untouchables checked
  before every mark: CORRECTION grade never marked; edited
  ids computed ahead (editedLessonIds — ledger sha moved OR
  no ledger line proves the node ours) and supersede's own
  grade + edit fences stand behind the plan. Budget
  CONSOLIDATION_BUDGET = 25 marks per run (the lane's
  number; the charter left it to the lane), truncation
  journalled in the one aggregate line. Scans
  vault/lessons/ only; marks only through
  NovaLearning.supersede; nothing deleted, ever.
- RP-216-FL7 — BUDGET_CHARS: NO IMPACT. The steering block
  rides inside the existing daemon-lines block and is
  capped at 600 chars; the Vc108 fa6 all-caps proxy does not
  count daemon lines, and Vc108PermanentBudgetFixture
  re-runs 54/0 on this tree — BUDGET_CHARS stands at 98,350,
  no re-pin.
- RP-216-FL8 — PRESERVATION NOTES (honest edges). Two
  fixtures fail on this tree for reasons that predate the
  cut and are identical on the combined base: AuditFixFixture
  does not compile against the combined base (it names
  NovaWorkServiceDuties, removed by vc212 §DAEMON-BACK), and
  HomeGateFixture's homegate.base-ungated leg asserts the
  BASE is ungated while the combined base already carries
  the §HOME-GATE fix (the leg was written against the
  pre-amendment frozen base). Neither is this cut's delta:
  NovaMainActivity.kt is byte-identical in both trees and
  no file either fixture reads was touched except
  NovaDaemon.kt/NovaChat.kt, whose HomeGate legs all pass.
  Device proof owed stands as the charter names it (a real
  failing task on the phone, the lesson in her cabinet, the
  next day's avoid-line in context; update persistence
  across the install).

## §STEPS-INFORMATION — FINAL CUT 2 (worker register, 2026-12-01)

Implemented exactly on the DESIGN of record
(~/workspace/nova-vc216-info/DESIGN.md §4.1, 12 file groups,
landing order) on top of FINAL CUT 1's state. The design's
two flagged owner calls stand as settled on its
recommendations: the substance line stands only when
`found` is non-empty; breakdown pictures stand as ONE
thumbnail strip (picture-per-row lives on the linksCard).
Proof build exit 0 (BUILD OK vc=216 vn=15.5.124, bridge
census PASS — 93 methods, missing: []); StepsInfoFixture
71 passed / 0 failed; OptionsLeakFixture 25 passed /
0 failed; StepsRailFixture ALL PASS (41 legs, NO re-pins);
Vc108PermanentBudgetFixture 54/0 re-run green
(BUDGET_CHARS 98,350 stands — no prompt text added).
Delta vs the combined tree: exactly cut 1's four files
plus this cut's intended files (named in RP-216-FI8).
Hard-outs byte-identical (NovaLogin.kt, NovaPermState.kt,
NovaAnswerStraight.kt; the assets tree diff is empty —
Soul + Master Record untouched, no asset added).

- RP-216-FI1 — THE RECORD (DESIGN §1.1). NovaSteps.Step
  gains `found` (cleanStepText-stored like its siblings)
  and `pics` (MutableList<Pic>, Pic(image, link, label));
  toJson riders fire only when non-empty — a payload-less
  record serializes byte-identically (fixture-pinned:
  no found/pics keys). emitRemote honours a pics array +
  a found field on both its update and create paths.
- RP-216-FI2 — THE FILL DOOR + CAPS (DESIGN §1.2/§1.5/
  §1.6). NEW FILE NovaStepPayload.kt: the Payload type,
  FOUND_CAP 120, detail ≤240, content lines ≤40 × ≤200
  (tail-kept with the "…(earlier output cut)" marker for
  terminal / head-kept ≤12 for excerpts), sites ≤10,
  docs ≤10, pics ≤4, diffLines ≤60, STEP_PAYLOAD_CAP
  6000 cutting content lines first (then diff lines;
  found/target never cut). Every payload string passes
  NovaSecrets.scan(...).redacted at the fill door —
  branch fills, stash fills and the engine net alike
  (fixture: synthetic key-shaped strings absent from the
  serialized record, redacted forms present). Carried
  source count: 311 → 312 files (the +1 is
  NovaStepPayload.kt, named here as ordered).
- RP-216-FI3 — THE FUNNEL + ENGINE NET (DESIGN §1.2/§1.4).
  executeToolStepped passes `out` into closeCall (the one
  funnel line, re-based on the loop lane's settled text;
  §LEARN-LOOP's observeToolOutcome call untouched beside
  it). closeCall(ctx, call, threw, out): engine-emitted
  steps gain deriveGeneric(out); adopted branch steps get
  BLANKS-ONLY fill (branch-filled wins — fixture-pinned);
  failures/refusals derive nothing (the standing
  NovaLoopHarness/NovaTurnWall classifiers). NovaStepEngine
  Row gains `found`; the step list shows it under the
  row's words (rebuildStepList — the one MainActivity
  seat beyond the brief's three, taken because Row.found
  otherwise reaches no surface; it is additive and
  renders nothing when found is empty).
- RP-216-FI4 — WEB + GITHUB STASHES (DESIGN §1.3/§2.1).
  NovaWeb.ogImageOf beside titleOf (og:image, fallback
  twitter:image, both attribute orders, absolute-ized
  against the final URL); searchTextDetailed /
  fetchTextDetailed return (text, payload), the string
  forms are wrappers, no fetch behaviour changes; search
  pics EMPTY by the legitimacy rule (fixture-pinned).
  NovaToolGithub's stash is set at the format seams
  (repo / search-repositories / search-users / contents /
  write_file) and consumed by the NovaChat branch via
  consumeStepPayload(); repo + search also stash the
  turn's linksCard results.
- RP-216-FI5 — DOORS + RUNNERS (DESIGN §1.3). runShellTool's
  settled-outcome site (and the chat-terminal door's twin
  site, which shares the shape) fills detail = the FULL
  command (settle word moves to state via done()/fail()
  with no detail), termLines = the scrubbed tail,
  found = exit line + the tail's last non-blank line, and
  the diffWatch delta captured BEFORE offerShellDiffs
  offers it live (shellDiffDelta: summed adds/dels +
  record-capped diffLines). Build doors fill `found` =
  the artifact line they already compose at their success
  settles (buildToolOutcomeText BUILD_OK, the narrate
  legs, buildAppTool's signed + hand-off settles).
  verifySignedAppTool authors NO step of its own — its
  artifact line reaches the engine-emitted step through
  the engine net (named here as the lane's reading).
  download_file fills found/target on the newest download
  step at the callback settle. NovaPhoneTools.runTool /
  NovaPhoneHands.runHands fill `found` at their SUCCESS
  settles (leg payload where composed, else the generic
  line) — the NovaPhoneHands delta is that ONE seam; the
  §STOP-FIX dispatch ground is not re-cut (diff-verified).
  device_files legs: read excerpt + found, list found,
  photos found + the _ID column capture (first photo's
  MediaStore URI rides pics), search found + target.
  Connectors fill generic `found` at their settles (one
  line each); Plaid takes the headline line ONLY.
  self_view mirrors its published record into the step's
  pics through the payload stash the engine consumes.
  edit_chat_message gains found "+A −D in <label>" and
  its record diff copy is capped at 60 (the live-diff
  surface keeps the whole diff).
- RP-216-FI6 — THE RENDER (DESIGN §1.7/§2.3/§2.4).
  railFamilyOf gains TERMINAL (head "Ran:", line
  "Ran <command's first line>", fail verb "Run");
  RailLine gains substance + pics (defaults — existing
  constructors undisturbed); railView renders the muted
  substance line under the label only when non-empty and
  opens the breakdown with the thumbnail strip (≤4, each
  tappable to its link); railBatchBreakdown joins member
  found lines; the up-top line (NovaUnderLogo) is
  unchanged. warmThreadImageUrl rides the warm road's
  shape (https only, image content type required,
  ≤512 KB, 10s timeouts, bounds-decode + down-sample
  ≤720px, in-memory cache keyed "url:<url>", failure =
  no picture slot, never a placeholder);
  cachedThreadImage is the strip/card read. NovaCards
  .linksCard renders the rider (≤5 rows, 56dp thumb,
  title bold 14, snippet muted ≤2 lines, host muted
  11.5, whole row ACTION_VIEW); "linksCard" joins
  MESSAGE_OBJECT_RIDERS so a warmed thumb re-renders.
- RP-216-FI7 — THE OPTIONS LEAK (DESIGN §3.3).
  splitOptions scans ALL matches and splits on the first
  yielding ≥2 (a <2 match never vetoes — fixture-pinned
  both ways; the taught case is unchanged). The door
  widens via isHerWordsKind (nova/note/sister) in
  appendMessage; the direct-put roads route through the
  split (NovaBookDoor.postNoteToChat, NovaImport
  .mergeChats per her-words message, the edit door's
  write in editMessageText). THE RENDER GATE:
  displayTextFor at messageView's her/note/sister body
  reads + addOptionsRow's parse fallback; the speaker
  (NovaMessageRead.pairsOf) and export
  (NovaChatExport.transcriptFor) reads take the gate's
  text element — those two files are in this cut's delta
  because the read sites live there, not in
  NovaMainActivity (named here as the lane's reading of
  the brief's item 10). LANE DECISION inside the gate:
  displayTextFor's labels come from the hardened split,
  but its BODY strips EVERY options block (even a <2
  block the split leaves as store text) — the only
  reading under which the fixture's pinned assertion
  (no rendered body on the gate's paths contains
  "[[options:") holds for the malformed-first shapes;
  splitOptions itself is unchanged.
- RP-216-FI8 — PRESERVATION NOTES (honest edges).
  (i) LearnLoopFixture re-runs 74 passed / 1 failed: the
  one failure is its cut-1 neighbours leg pinning
  NovaPhoneHands.kt byte-identical to the combined base
  — superseded by THIS cut's ordered runHands seam
  (RP-216-FI5); every §LEARN-LOOP functional leg passes.
  The re-pin (dropping NovaPhoneHands.kt from that
  fixture's untouched list) is the parent's to make; the
  fixture was not edited here. (ii) StepsVscodeFixture
  re-runs 27 passed / 1 failed: the one failure is
  vscode.logo-bigger-than-base, whose expectation is
  written against the pre-123 frozen base as args[2]
  (base wears 52dp); under this runner args[2] is the
  combined tree, which already wears 68dp — the leg's
  expectation depends on that base, exactly the case the
  brief names; every rail/dropdown leg this cut touches
  passes, and no logo seat was touched. (iii) No
  StepsRailFixture re-pins: the TERMINAL family is
  additive and no existing leg pinned shell-step line
  formation. (iv) Tools stay 63 and bridge 93: no tool
  declaration or bridge method was added — NovaWeb's
  detailed executors are internal seams, not tools.
  (v) Device proof owed stands as DESIGN §4.4 names it
  (the rail on device, the linksCard under a real
  answer, his photographed message rendering clean on
  his existing thread, remote thumbs on his network,
  the photos step's first-photo picture).

- **RP-216-FP1 (parent, final proof road) — LearnLoopFixture neighbour re-pin.** Cut 1's fixture pinned NovaPhoneHands.kt byte-identical to the combined base (true for cut 1's own delta). Cut 2's ordered seam (DESIGN §4.1 item 7: runHands' success-settle `found` fill) then changed exactly that one seam — parent diff-verified: the file's delta vs the combined base is the settle seam only, §STOP-FIX dispatch untouched. The pin was re-scoped to cut 1's own delta (NovaPhoneHands.kt dropped from the fixture's untouched list, comment in the fixture names why) — the RP-216-O5 house precedent: a gate-expectation correction, named, never silent.
- **RP-216-FP2 (parent, final proof road) — LoopRecoveryFixture neighbour re-pin.** Same class as FP1: §LOOP-RECOVERY's fixture pinned NovaPhoneHands.kt byte-identical to the frozen vc216 base; final cut 2's ordered runHands settle seam (DESIGN §4.1 item 7) changed that one seam afterward (parent diff-verified: settle seam only, §STOP-FIX dispatch untouched, and StopFixFixture — the pin of record for the stop discipline in that file — re-runs ALL PASS on the final tree). The byte-pin was re-scoped to §LOOP-RECOVERY's own delta with a naming comment in the fixture. No production file moved for either re-pin.

---

# APPENDIX — vc217 freeze (§OVERLAY-FIX, v15.5.125)

Carried forward beside the vc217 tree: PART ONE (the vc92
skills record) and every appendix through vc216 FINAL stand
as written. This appendix is the vc217 freeze lane's own
register. Scope: exactly the §OVERLAY-FIX — build 124's
resting overlay gap removed (the thread starts at the very
top, per the owner's approved preview); the zone's band
term stands. Nothing else.

## Re-pin register (RP-217-*)

- RP-217-F1 (FREEZE RE-PIN, gate-expectation correction,
  house style per the RP-216-O5 precedent) —
  OverlayFixture's `overlay.clearance-seam` leg pinned
  the source form "chatTopInset() + chatOverlayInset()"
  — the resting-padding growth vc216 amendment 3 added
  and vc217 §OVERLAY-FIX removes on the owner's phone
  report (the resting gap deviated from his approved
  preview). The pin described the defect itself; it
  moves to the seam's surviving truth:
  chatOverlayInset() stands AND feeds the zone's band
  term ("val band = chatOverlayInset() + zone.height").
  The removal itself is pinned positively by the new
  overlayfix.* legs (the resting form occurs 0 times in
  this tree, 5 in the 124 final source read as args[3]).

## Band decision (RP-217-B1)

- RP-217-B1 — THE BAND STANDS. tickChrome's zone-show
  band term (band = chatOverlayInset() + zone.height)
  keeps its chatOverlayInset() component whole. Evidence:
  the band is not a resting value — it applies only
  while the under-logo zone stands, and the offset is
  the zone's seat (sysTopInset + dp(84 + GAP_DP),
  GAP_DP = 4) expressed in the band, so the reservation
  seats the list below the zone's bottom edge. Removing
  it would re-open the vc215 clipping defect on the
  zone's surface (messages under the standing bubble).
  The owner's strike lands on the two RESTING writers
  only (applyWindowInsetsToChrome; tickChrome's
  zone-clear branch), which return to chatTopInset()
  alone. Full reasoning in FREEZE-REPORT.md ("The band
  call").

## vc217 leg 2 — §CLONE-TELL (owner addition, tapped 2026-12-02 05:16 EST)

- RP-217-C1 — THE TELL'S COMPOSITION. The clone watcher's
  BUILD_FAILED branch already read the job's log tail to
  classify the wall and then discarded it. The tell fills
  the step's payload from that same tail through the
  standing payload door: found = NovaCloneEngine.
  decisiveLine(tail) (new pure seam: the LAST line
  carrying a failure marker, else the last non-blank
  line, else ""), contentLines = tailLines(tail) (the
  tail's real lines, scrubbed + capped), pics = the repo
  record's picture where it stands. Her note gains the
  quote after the standing sentence — " Git's own words:
  “<clipLine(decisive)>”" — and the wall/pivot/blocker/
  journal behaviour is untouched. The success branch
  fills its findings line with the holds line it already
  computes for the repos index (commit · files · size);
  killed/still-running branches gain the tail's lines
  where a tail exists (killed may have none — nothing
  invented, no findings line there). The repo record is
  fetched at clone-plan time through her GitHub tool's
  own machinery (new seams repoRecordForClone /
  repoResultItem in NovaToolGithub) for github.com
  owner/repo matches only, and rides the step + the
  settle notes' linksCard through ONE defaulted optional
  parameter on NovaChat.noteWithIdleSteps (linksItems) —
  every standing caller byte-identical in behaviour.
  Delta: NovaCloneEngine.kt, NovaToolGithub.kt,
  NovaChatDoors.kt, NovaChat.kt (the one parameter).
- RP-217-C2 — FIXTURE CORRECTION (CloneTellFixture
  secrets leg). The leg first asserted the redaction
  marker as the literal "••••" inside the SERIALIZED
  record; org.json serializes • in its \u2022 escape
  form, so the serialized record carries the escape, not
  the literal. The leg now reads the marker in either
  form. The substance never moved: the token is absent
  from the record and from the note's quoted line, and
  the mask stands in its place (host-verified: found
  carries "••••O5p6" pre-serialization). No production
  file moved for this entry.

## vc217 leg 3 — §FACE-PACKAGE + item 5 (owner orders 2026-12-02 05:33–05:34 EST)

- RP-217-P1 — BUBBLE WIDTH (item 1). The cap is
  NovaChatListModel.BUBBLE_MAX_FRACTION = 0.82 of the
  thread's content width (bubbleMaxWidthPx), applied as
  maxWidth on both message bodies in messageView (his
  inside his bound row, hers START-aligned). Short
  messages hug their words as before; only long ones
  meet the cap. The cap applies in both bubble forms
  (ON and OFF) — it is a width discipline, not a bubble
  dress.
- RP-217-P2 — COMPOSER MEASURE (item 2). The field's
  growth already stood (vc60 G12: multiline, maxLines
  6, in-field scroll past the cap; the thread's bottom
  seat re-derives from the measured composerStackHeight).
  The resting cut is the composer CARD's vertical
  padding 8dp → 4dp a side: the bar at rest stands
  56dp (48dp input row + 2×4dp) against 124's 64dp.
  The + / mic / send seats and the under-composer
  toggle row keep their places and sizes.
- RP-217-P3 — ATTACHMENT THUMBNAILS (item 3): AUDIT
  OUTCOME. The shipped roads stand complete (composer
  strip preview via stageAttachment + attachThumb;
  in-thread picture via messageView's files loop →
  imageAttachmentView over the warm/cache road; the
  message circle via imageRecordsOf; chip + honest
  note on genuine decode failure). No root break was
  provable from source. The one soft seam found: the
  strip's preview decode was single-shot — a first
  decode returning empty left the strip bare forever.
  Hardened at that seam only: on an empty first decode
  the picture warms through the standing warm road and
  ONE generation-guarded re-check (1200ms) reads the
  cache. Still nothing → the chip stands. Device proof
  settles whether his path was this seam.
- RP-217-P4 — BUBBLES ON/OFF (item 4). The pick lives
  in NovaSettingsLook beside the sliders (BUBBLES_KEY
  "messageBubbles", stored "on"/"off", default ON =
  today's look; the pure seam bubblesShown(stored) is
  false only for "off"). messageView reads
  bubblesShown() live at build time: OFF takes both
  bodies' background and padding box out (plain text
  on the chat ground); the stamp/edited/actions rows,
  attachment chips and cards keep their places. The
  Settings card is the page's optionRow idiom
  (bubblesCard). The vc206 "no bubble-background
  control" exclusion governed a colour control; this
  switch is his explicit order of 2026-12-02 05:33 EST.
- RP-217-P5 — SCROLL DISCIPLINE (item 5). The follow
  machinery already stood (chatWasAtBottom via
  followAtBottom at CHAT_NEAR_BOTTOM_DP = 48; entry
  bottom intent; no yank while reading; the arrow —
  newMsgPill, a 38dp primary disc — with its tap pin).
  The one gap: the arrow stood only when a message
  LANDED while he read up. The cut: the pure seam
  NovaChatListModel.jumpArrowShows (not following AND
  [a whole message below the fold OR the last item's
  remaining tail past CHAT_ARROW_FAR_DP = 160]) drives
  a show from the scroll listener itself, through the
  new showJumpArrow() helper (the margin re-derive
  renderChat's grew branch already performed; that
  branch now calls the same helper). Thresholds of
  record: near = 48dp (follow), far = 160dp (arrow
  when the last item is visible but its tail runs
  long); a whole message below the fold always counts
  as too far.

## vc217 disk record

Regenerable build output freed during this lane, named:
the failed proof attempts' tree/build + tree/build-out
(twice — the sign step died mid-write on the workspace
quota at ~245MB of the signed file until headroom was
made); ~/workspace/nova-vc216-combined/tree/build-out
and ~/workspace/nova-vc216-loop/tree/build-out (1.3G
each, spent 124 lanes' proof output). No source tree,
report, register or delivered file was freed.

---

# APPENDIX — vc217 FINAL combine lane (build 125)

This lane merged the REAL ENGINES delta (vc218 lane,
frozen CLEAN) onto the frozen 125 tree and proved the
whole build. Source-only; NO BAKE (parent bakes).

Combine delta — COMPLETE: exactly 4 files added to the
125 frozen tree, byte-identical copies from the vc218
tree: project/src/com/nova/agent/NovaEngines.kt,
NovaEngineBrains.kt, NovaEngineCodegen.kt +
tests/fixtures/EnginesFixture.kt. Nothing else changes;
stamps stay vc217 / v15.5.125; hard-outs byte-identical;
whole-tree diff vs the 125 tree = those 4 files.

Censuses on the combined proof APK: assets 254, bridge
93 PASS, tools 63, carried 377 (the 125 tree's 374 + the
3 engine files), Linux payload at pin 2ebe7554….

Proof road: proof build BUILD OK (443,146,065 B, sha256
aa062a49…); lane runner ALL PASS incl. EnginesFixture
48/0, LoopRecovery 62, LearnLoop 74, StepsInfo 71;
freeze runner ALL PASS; extended runner ALL PASS;
presence + absence ALL PASS incl. the engine ride legs.

Disk record: freed regenerable build outputs ONLY —
nova-vc217/tree/build + build-out, nova-vc218/tree/
build + build-out, nova-vc216-final/tree/build,
nova-vc216-combined/tree/build. No source tree, report,
register, or delivered file touched.

Not built (from the engines register, named): no chat
tool door over the registry (fork F1); the loop does not
yet route work turns through the planning/reasoning
engines (fork F2, after device proof); the bot registry
itself is not built — the creative engine emits its
definition shape only.


# PART — vc218 lane register (build 126, MAUS BUILD A + §TOP-FLOAT + §FOLD-FIX + §STEP-PACE)

# DISPOSITIONS — Nova build 126 (vc218) MAUS BUILD A lane register

Lane: ~/workspace/nova-vc218-build/ · tree: ~/workspace/nova-vc218-build/tree
Base: ~/workspace/nova-vc217-final/tree (build 125 final). Charter:
~/workspace/nova-openmausbot/CHARTER.md. (~/workspace/nova-vc218/ holds the
engines lane's reports — untouched by this lane.)

## Disk record

- 2026-12-02: quota probed with fallocate — 500M OK / 1G FAIL at lane start
  (df showed 43G free; the write quota is the binding limit, per the standing
  lesson). Freed REGENERABLE BUILD OUTPUTS ONLY, named here:
  nova-vc217-final/tree/build-out (1.3G), nova-vc217-final/tree/build (426M),
  nova-vc216-loop/tree/build (426M), nova-vc214/tree/build-out (79M),
  nova-vc214/tree/build (3.4M). No source tree, report, register, or delivered
  file touched. The delivered 125 APK in ~/workspace/your_files/ stands.
- Tree copy: tar pipe (cp discipline — no rsync), build/ + build-out/
  excluded; hardlinked files in the copy: 0; diff vs base: 0 lines.

## Named deltas and decisions

- D1 — NO live credential value appears in code, fixtures, or this register.
  The owner's pasted pairing link was never read by this lane; fixtures use
  fabricated structural samples (host `maus-pc.example`, token-shaped strings
  of invented characters).
- D2 — RELAY/E2E SCOPE: the pairing link's relay candidates ride the host's
  Noise e2e session. Build A does NOT implement the Noise client; a relay
  candidate is parsed, ordered (F4: tailnet → relay → LAN), and its probe
  reports the named reason "the relay road rides the e2e session, which this
  build does not yet speak" — it can never yield CONNECTED. Tailnet (HTTP
  inside WireGuard, per the companion README's own recommended direct route)
  and LAN/Bonjour direct transports are carried whole. Named here so the
  absence is a decision on record, not a silent gap.
- D3 — The link's `secretKey` field: parsed for PRESENCE only. Its value is
  never stored, never logged, never used by Build A (it belongs to the e2e
  session, D2). The one-time `token` credential is the only value pairing
  consumes, and it is exchanged at once for the device token.
- D4 — NO chat tool door in Build A: the charter carries none (the seat rides
  the group room; the door rides Settings › Link). Tool census therefore
  unchanged (63) and bridge census unchanged (93) — named, not silent.
- D5 — NO manifest change: fork F5 (paste/scan in the door, no new deep-link
  scheme) carried as settled. Pairing intake is paste-in-door; the QR scan
  road (NovaLinkScan) is NOVA1-shaped and is not bent to Maus in this build —
  named absence.
- D6 — Assets: none added, none removed. Embed set unchanged (assets 254
  expected; measured at proof).
- D7 — The refusal-gate family (NovaSelfMaintain*, gates G1–G4, name-rule
  scan) is byte-identical to base — verified by whole-tree diff at freeze.

## Files changed (filled per leg)

- NEW project/src/com/nova/agent/NovaMausLink.kt — the link: pure pairing
  parser (structure only), state root `mausLink.v1`, wire builders/parsers
  for the companion surface (POST /api/pair, GET /api/health, GET /api/bots,
  POST /api/bots/{id}/messages, PATCH /api/bots/{id}/cards/{cardId},
  POST /api/bots/{id}/interrupt), HttpMausTransport (Bearer, no Origin),
  runCheck honesty, pairFromLink (vault fail-closed), unpair.
- NEW project/src/com/nova/agent/NovaMausSeat.kt — the seat engine: pure
  arrival/approval extraction, crossRoomLine (STOP pre-check, journalled
  refusals), pollReplies (arrivals through the one door, dedupe ring,
  approval surfacing), answerApproval (his words only), interrupt.
- NEW project/src/com/nova/agent/NovaSettingsMaus.kt — the Settings › Link
  OpenMausBot section: status/check, paste-pair, two never-merged switches,
  designated-bot pick, pending approvals answered in his words, interrupt,
  unpair.
- EDIT NovaGroupChat.kt — SPEAKER_MAUS + colour + name; participants()
  gains the seat (defaulted param, standing callers unchanged); append()
  refuses maus like pc; appendMausArrival (the one arrival door);
  mausConnected/mausStateLine beside the pc pair.
- EDIT NovaChat.kt — ONE leg in postGroupMessage: while the seat is live,
  his room line crosses via NovaMausSeat under the turn's stop flag.
- EDIT NovaMainActivity.kt — the group sheet: participants read with the
  seat, mausStateLine under pcStateLine, receive-road kick on refresh.
- EDIT NovaSettingsLink.kt — linkPage renders NovaSettingsMaus.section.
- EDIT NovaVault.kt — KEY_SLOTS gains "maus-link" to "mausLinkToken".
- EDIT AndroidManifest.xml — stamps only: vc 217→218, vn 15.5.125→15.5.126.
  NO new intent filter, NO new permission (F5 carried as settled).

## §TOP-FLOAT (owner addition, his tap 2026-12-02 06:51 EST)

His words: "The messages have to flow underneath the steps up top as well —
overlay like the messages." The up-top steps bubble (switch OFF home) now
FLOATS over the thread like her logo: no reserved band holds the thread down.

- D8 / RP-218-T1 — OWNER-SUPERSEDED: the 125 freeze's band call RP-217-B1
  (the band term `chatOverlayInset() + zone.height` kept standing in
  tickChrome as the zone's seat reservation) is superseded by the owner's
  word. The band block in tickChrome's show branch is REMOVED; while the
  zone stands, the branch asserts the resting value chatTopInset() alone
  (write-only-when-different), exactly as the clear branch does. The
  clipping fear is answered by the bubble's own dress (§TOP-BUBBLE pill,
  brought to front as it shows — untouched) + the standing V14 fade scrim
  over the thread top (untouched), not by layout reservation.
  chatOverlayInset() stands as the named clearance measure (its last
  geometry use retired; the zone/menu seats' literals untouched). The
  home-gate is untouched: switch ON = no up-top zone at all.
  Fixture re-pins, all in OverlayFixture with RP-218-T1 comments:
  overlay.clearance-seam, overlay.band-keeps-pinned-literal,
  overlayfix.band-term-stands (expectations moved to the float truth);
  new legs topfloat.zone-float-seam, topfloat.no-zone-term-anywhere,
  topfloat.bubble-stands-and-leaves, topfloat.both-homes-gate-stands,
  topfloat.scrim-carries-readability.
- Files: EDIT NovaMainActivity.kt (tickChrome show branch + the clear
  branch's comment + chatOverlayInset's doc), EDIT OverlayFixture.kt.
  No Maus-leg file touched (NovaMainActivity was already a Maus-leg file
  for the group sheet; the §TOP-FLOAT delta sits in the chat-chrome
  ground only, named here).

## §FOLD-FIX — PROVEN ROOT (RP-218-F1) + §STEP-PACE (RP-218-P1)

### RP-218-F1 — the fold defect's root (PROVEN from source, 2026-12-02)
The parent's prime suspect (step-id instability) is DEAD, and suspects 2/4
are dead in their simple forms; the root is the VERSION seam:
- Step ids are minted once at emit (NovaStore.novaNewId) and carried in
  the record forever; both rail render sites pass the SAME activity set
  (railExpanded, NovaMainActivity:449) and the same toggle
  (toggleRailLine, symmetric add/remove + renderChatNow). Header
  children carry no click listeners that could eat the tap.
- BUT NovaChatListModel's reconcile leaves any row with unchanged id
  AND version untouched (prefix/suffix stand; a middle with identical
  ids becomes Change ops only "for the versions that moved"). The
  settled rail rides the MESSAGE row, whose version (messageVersion)
  folds kind/text/riders/runSettledTs+fade-bucket/revealShownLen and —
  for record-carrying messages — the work-live SWITCH state, but NEVER
  the rail's expansion state. The live rail's stepsVersion likewise
  folds episode ids/states/settledTs + visible-line count, never
  expansion.
- So a fold tap flips railExpanded and calls renderChatNow, the
  reconcile computes an identical version, and the row is never
  rebound: the breakdown stays painted. While a job runs, step events
  keep moving stepsVersion for other reasons, so taps APPEAR to work;
  after settle, the fade bucket (32 × FADE_MS) and reveal movers die
  and every later tap is invisible — exactly the device report (a
  settled message's step will not fold).
- THE FIX at the root: a pure stamp, NovaStepsView.railExpansionStamp
  (episodes, expandedKeys) — folds each FORMED line id's membership in
  formation order — folded into BOTH version computations
  (messageVersion's carriesRecord branch, over the same episodes/steps
  array messageView renders; and the live stepsVersion, over the live
  record). A tap now moves the version, the Change op fires, the row
  rebinds folded/open. Formation identity carries the rest: a batch
  line's id IS its first step's id (a lone step expanded before its
  run grew stays expanded as the batch); the edits summary and totals
  ids are stable once standing. Named edge (not the defect): a step
  expanded while running that then FAILS re-forms under id+":fail" —
  the failure line is a new line and stands folded.
- Scope (owner note 06:55 EST): ONLY the rail steps in the chat
  messages — the live STEPS row + settled message rows. No other
  dropdown (seat, Settings pickers) is touched.
- Fixture: StepsVscodeFixture gains the fold section — stamp moves
  iff a formed line's membership moves; toggle twice restores the
  stamp; stamp stable across a re-render with the same set; a
  non-line id never moves it; batch/edits/totals ids fold; source
  legs pin both version folds in NovaMainActivity.

### RP-218-P1 — §STEP-PACE (owner amendment, 2026-12-02 06:56 EST)
His words: "Speed up the steps only in the chat." This AMENDS his
settled "slow, at a reading pace" form (RAIL_PACE_MS = 1200) BY HIS
OWN WORD, for the in-chat rail only. Sharing check (done before the
cut): the pace functions' only production consumers are the chat rail
itself (railView, the render scheduler's railNextRevealMs, and the
STEPS item's stepsVersion visible-count) — the UP-TOP zone never
reads them; its one line fades on NovaUnderLogo's own hold machinery
(STEP_FADE_HOLD_MS family), untouched whole. The pace still SPLITS by
surface, so no present or future zone-paced read can inherit the
chat's faster beat:
- RAIL_CHAT_PACE_MS = 600 (half of 1200; a line every 0.6 s still
  lands one-by-one and readable, never a blink-batch) — the in-chat
  rail's pace: railRevealTimes / railVisibleLines / railNextRevealMs
  take paceMs defaulting to it; railView, the scheduler and the
  stepsVersion count all ride the default, so version, scheduler and
  paint move on the same beat.
- RAIL_PACE_MS = 1200 STANDS as the named standing pace, available
  as the explicit paceMs any up-top-paced read must pass; the up-top
  fading steps keep their standing behaviour untouched, per his
  scope words (their machinery was never on this constant).
- railSpec().paceMs reports the chat rail's pace (the spec is the
  in-chat rail's form).
- Fixture: StepsRailFixture's pace legs re-pin to RAIL_CHAT_PACE_MS
  spacing + new legs (chat pace == 600 named; an explicit
  RAIL_PACE_MS read still spaces 1200; RAIL_PACE_MS stands at 1200).
- (An earlier draft of this entry claimed the zone shared the
  constant through the stepsVersion hash; source check killed that
  reading — the hash is the chat rail's own version — and the one
  production edit made under it was reverted in the same hour.)

## Checkpoints (continued)
- [x] §FOLD-FIX cut: NovaStepsView.railExpansionStamp + both version folds in NovaMainActivity; StepsVscodeFixture fold section + band-leg re-pin — ~07:00 EST
- [x] §STEP-PACE cut: RAIL_CHAT_PACE_MS=600 split in NovaStepsView; StepsRailFixture pace legs re-pinned + split legs — ~07:00 EST

### Lane-setup correction (2026-12-02, freeze run 1)
The freeze runner's first pass failed ONLY Vc92SkillsFixture: the
lane-root DISPOSITIONS.md is a CARRIED record (PART ONE = the vc92
skills dispositions, 250 lines; lane registers append as later
parts), and this lane had opened a fresh register at that path,
displacing the carried part. Restored: the vc217-final file carried
forward whole, with this lane's register appended as its next part
(250 disposition lines verified present). A lane-setup fault, not a
source defect; the freeze battery re-runs against the restored file.

## §ENGINE-WIRING (RP-218-E1) — owner correction 2026-12-02 07:30 EST

His word: the wiring (the 125 engines charter's forks F1 + F2) moves
UP into this build — "the wiring is the heart of real." Cut whole:

- NEW NovaEngineWiring.kt — F2's turn circuit + F1's door, cores
  pure over (ledger, BrainPort, clock) in the house idiom:
  - planGate: NovaEngineBrains.planFor over her router
    (NovaBrains.sendSync via routerPort). A validated plan is
    admitted to the shared EngineLedger as a RUNNING PLANNING job
    and held as a PlanRun; a refusal (checkless step, cycle,
    malformed-after-one-repair, job cap) admits NOTHING and its
    record line says the turn works without an engine-held plan.
  - settleGate: NovaEngineBrains.reasonAbout judges the turn
    (goal + the plan's checks + the recorded work outcomes);
    settlePlanRun settles the run mechanically — steps land in
    order, one per successful call; the first failed call fails
    the next step (run BLOCKED naming it, dependents skip);
    unrun steps are counted unrun, never dressed. Ledger job:
    DONE only when the plan completed AND a checked verdict
    stands; BLOCKED otherwise, note carrying both halves.
  - stopGate: a stopped turn settles its job STOPPED; the stop
    road takes no brain port — no verdict is ever called on a
    stop (STOP supremacy).
  - The ledger is ONE shared instance persisted in her settings
    (enginesLedger.v1, EngineLedger's own JSON) — the wiring and
    the chat door read the same truth.
  - Work outcomes are read with NovaDaemon's own failure
    markers, so the wiring's record never disagrees with the
    turn's other records.
- NovaChat seams (3, all guarded try/catch like their
  neighbours): onWorkCall + onWorkResult at the work-call funnel
  (beside §LOOP-RECOVERY's footprint); onTurnSettle at
  appendNovaWithSteps' head (before the steps snapshot, so the
  verdict step rides the turn's own record); executeTool gains
  "engines" -> NovaEngineWiring.toolEngines(args) at the funnel's
  dispatch (every standing door above it keeps its say).
- F1 in NovaBrains: ALL_TOOL_NAMES 63 -> 64 ("engines" appended
  at the END, standing append rule); ENGINES_DESC +
  toolOaEngines/toolGEngines (both provider shapes); the door
  rides the PLANNING + WORKING seats beside bus_sync. TOOL
  CENSUS DELTA NAMED: +1 (64). Bridge census unchanged (93) —
  the door is a chat tool, not a bridge method.
- toolCore (the door's whole logic, pure): list names all 18
  with live counts; start admits a RUNNING registry job and its
  answer NAMES what a registry job is (a ledger record holding
  the engine's seat — no fake run); stop by job / by engine /
  all (stopAll); ledger reads every job with state + note;
  unknown engines and double-stops refuse, named.
- Fixture: EnginesWiringFixture (new, in the lane runner) — a
  wired turn end-to-end over a scripted BrainPort (the circuit's
  network edge, the house stub idiom), the refusal legs, the
  settle discipline (blocked-at-step, unrun-counted,
  verdict-refused, stop), the outcome read, the door's legs,
  ledger JSON round-trip, and the source seams.
- Shared ground named: NovaChat.kt (also a Maus-leg file — the
  wiring seams sit in the turn funnel + settle + dispatch,
  disjoint from the Maus group-fan-out leg) and NovaBrains.kt
  (no other leg touches it). Carried source 380 -> 381
  (NovaEngineWiring.kt); presence script updated (section 14).
- Budget pins: the tool-budget fixtures re-derive at freeze;
  any pin that moves with the +1 tool is re-pinned from the
  derivation and named in the freeze report.

## Loopback environment finding (RP-218-X1) — 2026-12-02

This subagent's exec context intercepts raw outbound TCP (a
permissions gate: a probe socket received the banner "muse:
Other TCP connections is turned off for this assistant… switch
other_tcp from Deny to Ask" and was reset). Every loopback-HTTP
fixture leg therefore fails IN THIS CONTEXT while its pure legs
pass: BusSyncFixture 9.1, Vc102LinkFixture's probe/WS legs, and
MausLinkFixture's socket legs (HttpURLConnection reads code -1).
Not a source defect — the standing fixtures anticipate a host
that refuses loopback (BusSync's NOT EXERCISED idiom).
- MausLinkFixture adapted to that idiom: a wire probe decides —
  real HttpMausTransport when the host allows (every core leg
  then runs over the real wire), else an in-process transport
  into the same sidecar serve() (identical request recording +
  responses) with the wire hop printed NOT EXERCISED — a device
  leg owed, never faked green. The dead-candidate leg accepts
  either named failure shape (the host decides which).
- BusSync/Vc102Link are standing fixtures, not edited here;
  their lane-runner state in this context is reported as
  environmental in the freeze report, with the recommendation
  that the parent re-run the lane runner in its own context
  (where the 125 battery passed whole) or the owner flips the
  other_tcp permission.

## §DIFF-BAR-CLEAR (RP-218-D1) — owner defect report 2026-12-02 07:40 EST

His screenshot: the files-changed line ("4 files changed +221 -0")
stands after the job ends. The surface is the composer's files
pill (NovaMainActivity.filesPillBar, driven by refreshFilesPill) —
the only live files-changed display; NovaStepsView's blue status
bar rides episodesView, which has NO callers in the transcript
(dead since OWNER RIDER 2), and the rail's totals line is a
settled record line inside the message, not this bar.

PROVEN SEAM (two halves):
1. THE COUNT WAS UNSCOPED: refreshFilesPill read
   NovaSteps.liveFilesSummary() — a summary over the WHOLE live
   list (allSteps()), every owner's steps. The settling turn's
   own steps drain in its settle (drainSettledEpisodes), but any
   other residue in the list — another owner's undrained steps,
   a background job's edits — keeps the count non-zero, and with
   any turn live (or remoteActive standing) the pill repaints
   with counts that are not the live turn's. The display was
   session-shaped, not turn-scoped.
2. THE REFRESH HAD NO SETTLE DRIVE: refreshFilesPill was called
   ONLY from renderChat. The settle transition itself
   (markSettledAndNotify -> onComposerStateChanged) refreshed
   the composer actions — the documented fix for this same
   defect class at NovaChat:488 — but never the pill, so the
   pill's clear waited on whatever chat render happened next.
PARENT'S SUSPECT, CORRECTED PLAINLY: NovaPendingCard holds NO
"files changed this session" record — its only contact with the
pill is stripOffsetPx MEASURING the composer strip (read-only,
its doc says so). The state that outlives the turn is the
unscoped live list above, not a pending-card record. No
NovaPendingCard file is touched; its other readers (the
new-message pill's offset math) are untouched.

THE FIX (turn-scoped display; the session record underneath is
not a record at all — liveFilesSummary stands untouched for any
whole-list reader; the pill was its only caller):
- NovaSteps.uiFilesSummary(): the same summary over the UI read
  (steps() — the active owner's steps + wire-owned), and
  NovaSteps.filesPillShows(busy, remoteActive, summary): the
  pure show decision (live AND count > 0).
- refreshFilesPill reads the scoped count + the decision seam.
- The onComposerStateChanged answer in NovaMainActivity now
  calls refreshFilesPill() beside refreshComposerActions() —
  the pill's clear is part of the settle transition itself.
- Fixture: FacePackageFixture gains the §DIFF-BAR section —
  NovaSteps driven live: counts (4 files +221 -0, his numbers)
  stand + stable while the turn is live; another turn's edits
  never enter the count; after the turn's drain the count is
  zero and the decision is closed under both gate shapes;
  absent on re-entry; source legs pin the scoped read + the
  settle refresh.

## §SHOW-USAGE (RP-218-U1) — owner word 2026-12-02 07:57 EST

His words, from watching MausBot's screen name its model +
running tool: "It needs to show all the things I'm using."
The work display now names everything in use, each name read
from the machinery's own record — never inferred for display:

- Step.via (NEW field, persisted only when non-empty, restored
  through the same seams as `found`): the named machinery
  behind a step. NovaStepsView.railStepBreakdown appends it as
  the breakdown's last line when the record carries it; no
  record, no line.
- THE AGENT/TOOL: NovaSteps.subsystemForTool(tool) — keyed on
  the tool runner's own record (the dispatched call's
  registered name; NovaChat.executeTool's dispatch is the truth
  mirrored): phone_hands -> NovaPhoneHands, browser_job ->
  NovaAgentBrowser, bash/shell/exec/linuxRunCommand ->
  NovaLinux. Every other tool maps to "" — no named subsystem,
  no name shown. NovaSteps.stampViaForCall stamps the steps a
  call emitted (they carry its call id from beginToolCall),
  blank vias only; the stamp rides executeToolStepped's
  finally, beside closeCall.
- THE ENGINE + THE MODEL: NovaEngineWiring.RouterPort (now a
  class) records lastServedModel from every reply's
  BrainReply.dispatch — the router's own record of the
  answering slot, fallthrough included. usageVia(engine, port)
  builds the display string from NovaEngines.descriptor's
  title + that model; planGate's Held.via reads the engine
  FROM THE LEDGER JOB's own engine field; settleGate's
  Judged.via names the reasoning engine (registry descriptor)
  + the verdict call's serving model. The shells stamp via on
  the plan step and the verdict step. A port with no dispatch
  record yields the engine name alone — no model invented.
- Homes: the names live in the steps' SUBSTANCE (breakdowns),
  per the leg's own "step line or its substance line" wording;
  her doing/header lines keep her words (the BUILD 67 ruling
  stands untouched). The seat bar and Settings are untouched.
  Both rail homes read the same episodes, so the up-top
  bubble's rail feed carries the same substance.
- Fixture: EnginesWiringFixture gains the §SHOW-USAGE section
  — a worked turn (plan via "Planning engine · model-a-head",
  verdict via "Reasoning engine · model-a-head"), a
  fallthrough turn naming the second slot's model, a
  record-less port naming no model, the subsystem mapping
  legs, and the stamp/display legs.

## Proof build #2 + the disk weather (2026-12-02)

Build #2's kotlinc PASSED over the then-current source (Maus +
TOP-FLOAT + FOLD + PACE + WIRING + DIFF-BAR Kotlin compile),
then javac failed on a missing androidx classpath: the run's
build-out intermediates had been removed mid-run (the storage
sweep). Proof build #1's tree/build outputs, incl. the signed
FINAL, were eaten by the same sweep afterwards; build #1's
numbers stand in this register + the gates log from when they
were verified live. Later the write quota itself exhausted
(df shows 43G free; the quota is separate): freed, named —
100 regenerable fixture-out dirs across the delivered lanes
(vc19x–vc216, incl. vc214-amend's nested tree/tree build +
build-out). Frozen trees, registers, reports and delivered
files untouched. The definitive proof build runs over the
FINAL tree (all legs incl. §SHOW-USAGE) with gates + presence
immediately on completion; if the quota kills it mid-run, the
staged completion of build #1's precedent is the road, and
whatever stands is named in the freeze report.

## Compile fix (2026-12-02, proof build #3)

Proof build #3's kotlinc caught one error in §SHOW-USAGE:
stampViaForCall iterated `live` (List<Episode>) — Step is an
Episode subtype; the loop now reads allSteps()
(List<Step>, filterIsInstance) like every other step read.
One-line fix, no behaviour change. Any snapshot of this tree
taken before this fix carries the defect and fails kotlinc at
NovaSteps.kt:2273-2274 — the combine coordinator should take
the tree at THIS freeze, not an earlier snapshot.

## Battery findings + re-pins (2026-12-02, after proof build #3)

Proof build #3 (the first over the full final source incl.
§SHOW-USAGE): BUILD OK — Nova-parity-dev.apk 443,227,985 B,
SHA-256 7c15423e..., vc=218 vn=15.5.126, signer a8b97f7a...
(the fictional freeze keystore), build.sh gates ALL PASS
(bridge census 93 PASS — unchanged, as named; every asset pin
PASS). Presence-absence: ALL PASS (107 lines; carried 381,
assets 254, linux-payload.zip at pin 2ebe7554...).

Lane battery run: every leg fixture ALL PASS — MausLinkFixture
62/0 (loopback wire hop NOT EXERCISED per RP-218-X1, printed),
EnginesWiringFixture ALL PASS (incl. §SHOW-USAGE),
FacePackageFixture ALL PASS (incl. §DIFF-BAR), StepsVscode
(§FOLD-FIX), StepsRail (§STEP-PACE), Overlay (§TOP-FLOAT),
plus the standing neighbours. Failures, classified:

1. Roster pins (SourceWorkFixture F1, MarketingAbsenceFixture
   J2): pinned roster 63 / tail bus_sync — the +1 engines door
   (owner-ordered, appended at the end per the standing rule)
   moves both. RE-PINNED from the derivation: 64 / tail
   "engines". The fixtures' subjects stand checked by their
   neighbouring legs (diff_files absent, marketing absent —
   both PASS).
2. SlashCommandsGFixture G3 (3 legs): the slash census moves
   +1 with the door (disconnected 91 -> 92, all-connected
   103 -> 104 / tools 64) — re-pinned with derivations. AND a
   REAL product gap the fixture caught: the engines tool stood
   RAW in "More" (uncurated). FIXED in production:
   NovaSlashRegistry gains the engines curation entry beside
   bus_sync (slash "engines", group "Linux & building"), the
   same form every door before it got. This production edit
   post-dates proof build #3 — proof build #4 re-proves the
   final tree.
3. GroupChatFixture face legs (2): pinned the pre-vc213 form
   (a labelled Group tab in the top bar) — the tab moved into
   the share (Open) menu in vc213 §ICONS (build 121, owner's
   word) and the legs fail IDENTICALLY ON THE BASE. Re-pinned
   to the shipped truth (toggleGroupPanelDoor + the Group row
   in NovaChatExport.buildOpenMenuRows; TabsRestoreFixture
   pins the same form and passes). Pre-existing staleness,
   not a delta of this build.
4. BusSyncFixture 9.1 + Vc102LinkFixture probe/WS legs:
   RP-218-X1 environmental (this context's loopback refusal),
   named, parent re-run recommended.

Freeze + ext runners run against proof build #4's classes
with the lane battery re-run.

## Latch-array defect + budget re-derivation (2026-12-02, freeze battery)

The freeze battery caught a REAL defect in §ENGINE-WIRING's
F1 cut: allOaTools()/allGTools() — the valve latch's full
arrays — are hand-built literal put-chains, and the engines
tool never joined them (the seat arrays build through the
oaToolFor/gToolFor dispatch, which DID carry it, so narrowed
seats were right and the latch was wrong: with the valve open
a turn would have sent 63 tools, the engines door missing).
Measured on host (BudgetProbe against the freeze classes):
allOaTools/allGTools carried 63 names, missing [engines].
FIXED in NovaBrains: .put(toolOaEngines()) /
.put(toolGEngines()) appended at the END of both chains,
standing append rule, beside the vc211 tail note.

BUDGET RE-DERIVATION (the vc129 rule, as RP-211-10 before):
the engines door rides PLANNING + WORKING, so the
all-connected WORKING maximum (Vc108ToolLoadingFixture's
INFO measure) moves 82,683 -> 83,798. TOOLS_BUDGET_CHARS
re-derived in production: 83,798 + 250 = 84,048 -> 84,050
(NovaBrains, with the derivation written into its doc in
the standing form). Fixture pins re-pinned from the same
derivation: Vc108ToolLoadingFixture (census literal +
"engines"; PLANNING/WORKING seat literals + "engines";
V7 constant pin 84,050; V3 label), Vc124ApkFixture
(constant pin 84,050), McpMarketplaceFixture 7.1 (64, tail
...bus_sync, engines), SubAgentsFixture census (64). The
Vc108 trim band re-pins from the post-fix full-array INFO
measure when the freeze runner re-runs. Proof build #5
re-proves the final tree (the two production edits above
post-date build #4).

## FREEZE VERDICT (2026-12-02)

FREEZE: CLEAN — with the one named environmental exception
RP-218-X1 (five loopback legs; parent re-run recommended).
Proof build #5 over the final tree: BUILD OK, Nova-parity-dev.apk
443,227,985 B, SHA-256 f14998fa..., vc=218 vn=15.5.126, build.sh
gates ALL PASS (bridge census 93). Presence ALL PASS (carried
381, assets 254, payload pin 2ebe7554...). Freeze runner ALL
PASS, extended runner ALL PASS, lane runner green except
RP-218-X1. Full report: FREEZE-REPORT.md in this lane. The tree
is HELD INTACT as the combine base.

---

# BUILD 28 COMBINE REGISTER (vc219-final) — appended by the combine coordinator, 2026-12-02

The combined tree: ~/workspace/nova-vc219-final/tree = the SHIPPED
126 tree (nova-vc218-final/tree, copied source-only, post-copy diff
0 lines, hardlink count 0) + the three lane deltas below + the
combine's own joins. Stamps set here: versionCode 219 /
versionName 15.5.127 (manifest diff vs the shipped base = the two
stamp lines only).

## Per-lane merges

LANE 126 (vc218-build, FREEZE: CLEAN; tree taken AT the freeze —
post-stampViaForCall-fix, per the lane's note): 24 files copied
straight (NovaBrains, NovaChat, NovaMainActivity, NovaSettingsLink,
NovaSlashRegistry, NovaSteps, NovaStepsView + NEW NovaEngineWiring,
NovaMausLink, NovaSettingsMaus + 14 fixtures incl. NEW
MausLinkFixture, EnginesWiringFixture). NovaVault, NovaGroupChat,
NovaMausSeat joined by hand (below). Manifest NOT taken (stamps).
LANE 128 (vc220, FREEZE: CLEAN): NovaMausWork.kt + NovaMausRoomWork.kt
+ MausWorkFixture.kt copied straight; its NovaVault delta joined
into the three-way (below); combine flags C1-C7 dispositioned below.
LANE 129 (vc221, FREEZE: CLEAN, owner's clearance of record
2026-12-02 07:38 EST "Process the payload — build her ear in"):
the 6 files copied last (setup-voice-stack.sh, NovaLinux,
NovaVoiceStack, NovaSettingsVoice, Vc107LinuxFixture, then
linux-payload.zip). The 5 code files' base copies in the combined
tree were verified byte-identical to the 125 base before the copy
(lane 127 never touched them), so the delta applied clean.

## The joins, line by line in substance

NOVA-GROUPCHAT (three-way: 125 base / 127 shipped / 126 lane):
lane 126's file is the merge base (the production seat cut). Joined
IN from 127, each under a COMBINE JOIN comment in-source:
botSpeaker(); nameFor converted to 127's delegation pair (2-arg
delegates to the new 3-arg with botNames; vc218's Maus branch and
every 2-arg behaviour identical); participants(shapes, botNames)
overload added beside vc218's participants(shapes, mausSeat);
appendArrivedMaus added DELEGATING to vc218's appendMausArrival
(one write path — a maus note still ever comes through one door);
mausStateLine(connected: Boolean) overload added beside vc218's
mausStateLine(settings); standDownText added. COLOUR JOIN:
colorFor(SPEAKER_MAUS) carries vc218's 0xD98E2B; 127's 0xC8A24C is
superseded at this join (no fixture pins either literal; named
here, not silent).
NOVA-MAUSSEAT (two objects, one name): lane 126's 431-line
production object is the merge base; 127's contract members joined
IN under a combine comment: Port interface, @Volatile port var,
crossToHost, onHostLine (→ appendArrivedMaus), stateLine. No member
clashes (verified against both surfaces). THE BINDING (the brief's
join): object LinkPort : Port — connected() = seatLive(root) &&
root.verified (NovaGroupChat.mausConnected's own read);
deliverToHost rides crossCore over the live root + vault token +
HttpMausTransport, then saveMaus. installProductionPort()
(idempotent, never overrides a set port) is called from
NovaMainActivity's group-room surface beside the pollRepliesAsync
kick (the one combine edit inside a lane file beyond the joins).
NOVA-VAULT (C3, three-way): "maus-link" (A) + "maus-botkeys" +
"maus-deploys" (B) all stand in KEY_SLOTS after "pc-link", both
lanes' comments carried.
NOVA-MAUS-BINDING (NEW production file, the combine's wiring;
C1/C2/C4/C6): LinkPortBinding : MausLinkPort over NovaMausLink
(isPaired = doorState()=="CONNECTED", the port's own documented
standard; workRoadOn = workOn(root); companionCall adapts
liveEndpoint + HttpMausTransport + deviceToken to CallResult;
hooksBase reads the root's hooksBase or null — Build A learned no
separate hooks base at pairing, so the Bot API door refuses by
name until one stands; nothing guessed). HttpBinding :
MausHttpPort (raw POST, Build A's HTTP discipline). RoomSink :
RoomWorkSink posting as SPEAKER_NOVA via NovaGroupChat.append
(the only seat it can post under). Callers: deployBot (C6 — the
deploying turn's road to NovaMausWork.deploy), lifecycle, stopBot,
botApiMessage — each composing its outcome through
NovaMausRoomWork into the room. C5 verified, no join needed: both
sides carry {"text": ...} (NovaMausLink.messageBody /
NovaMausWork.runLifecycle). C7: stamps set by this combine (above).

## Incidents, named

I-1. The first proof-build run was killed by a runtime restart
during build.sh's verify stage (the signed APK stood; the gates
had not completed). The build was re-run whole via the launcher:
PROOF BUILD EXIT CODE 0, BUILD OK, every gate PASS.
I-2. The environment storage sweep (the same one lanes 126/128
recorded eating their intermediates) deleted the combined tree's
project/assets/linux-payload.zip mid-battery. Vc124ApkFixture's
signing legs and Vc107LinuxFixture's payload.asset-exists leg
failed on the absence — NOT on content. The payload was restored
byte-identical from the combined proof APK (sha256 f4c1f973...,
868,247,161 B) and the three affected runners re-run: freeze ALL
PASS, registry dispositioned below, ear Vc107 163/163 ALL PASS.
Final whole-tree diff re-verified: exactly the 38 registered
entries, nothing else missing.
I-3. Freed for quota, named, regenerable only: nova-vc221/tree/
build-out (2.6G) and nova-vc218-build/tree/build-out (1.3G) —
frozen lanes' intermediates; their proof APKs and registers stand.
I-4. Registry-runner mis-invocations (a runner defect carried in
the vc219 lane runner, the same one the vc218-final prep named):
its bare 2-arg runs of LearnLoopFixture/LoopRecoveryFixture crash
on args[2]; both fixtures pass unchanged in the same log's
dedicated 3-arg runs (LearnLoop 74/0, LoopRecovery ALL PASS). The
runner's verdict line reads FAILURES PRESENT on those two
invocations alone. Not a build red; no fixture or production file
altered.

## Censuses (measured on the combined tree / proof APK)

assets 254 (Δ0 vs 126) · bridge 93 (Δ0 — the engines door is a
chat tool, not a bridge method; census PASS on the proof binary,
43,051 method names, missing [], negative checks clean) · tools
63 → 64 (+1 the engines door; Vc108ToolLoadingFixture ALL PASS,
108 checks; TOOLS_BUDGET_CHARS re-derived 84,050 by lane 126 and
pinned green) · carried source 380 → 386 (+6 named: NovaEngine-
Wiring, NovaMausLink, NovaSettingsMaus, NovaMausWork,
NovaMausRoomWork, NovaMausBinding; −0) · payload v10 → v11, pin
re-derived ONCE on the combined tree: f4c1f97358e6a6344e8f7031e005-
f9ad13963c8a70f19cbede560ac75e58f6a2 — identical to lane 129's pin
(the combine changed no payload byte) and verified FROM the
combined proof APK.

## Battery (combined tree; JAVA_TOOL_OPTIONS=-Xmx3g throughout)

lane runner: ALL PASS except RP-218-X1 (below) — MausLinkFixture
62/0, EnginesWiringFixture ALL PASS, GroupChatFixture 28/0,
FacePackage/StepsVscode/StepsRail/Overlay ALL PASS · freeze
runner ALL PASS (re-run, I-2) · extended runner ALL PASS ·
registry runner: BotRegistry ALL PASS, GroupRoom ALL PASS,
Engines ALL PASS, Vc108 108/108 (I-4 disposition) · ext-registry
ALL PASS · Maus B runner ALL PASS (MausWorkFixture incl.) · hear
runner: WhisperHear 54/54, MicFix 21/21, ElevenLabsVoice 51/52
(W13 pre-existing, below) · ear runner: Vc107Linux 163/163 ALL
PASS (re-run, I-2) · presence + absence: ALL PASS (84 checks).

## Named reds / owed

RP-218-X1 — OWED TO THE PARENT: five loopback-HTTP legs
(BusSyncFixture 9.1; Vc102LinkFixture probeHealth ×2, WS ×2)
refused in this combine context too (raw loopback TCP gate;
BusSync's own summary: "loopback HTTP leg exercised: false").
NOT passed, NOT silent: the parent runs them at bake time in the
main context, where the 125 battery passed whole.
W13 — ElevenLabsVoiceFixture's voice-document leg: pre-existing
on the untouched base (the documents library is out by the
owner's ruling), named by lane 129 identically; not fixed over
(LAW 18).
NovaMausBinding carries no fixture of its own (both lanes' fixtures
bind fake ports by design); its proof is the production compile,
the port contracts' shapes, and the device proof owed with the
rest of the Maus road.

---

# APPENDIX — vc222 LANE REGISTER (build 29, leg 1: §CAMERA-FIX)

Lane: ~/workspace/nova-vc222 · Tree: ~/workspace/nova-vc222/tree
Base: the SHIPPED 28 tree (~/workspace/nova-vc219-final/tree),
copied source-only (build/ + build-out/ excluded; 1,874 files;
hardlink count 0 after copy; NovaMainActivity.kt + the payload
asset byte-identical at copy, payload pin f4c1f973... stands).
Owner order: 2026-12-02 12:45 EST, tapped + typed — "Put the
camera fix in 29."

## The delta (whole-tree diff vs base = exactly these 4 entries)

1. NEW project/src/com/nova/agent/NovaPendingCapture.kt
   (108 lines, production) — the PURE record decisions,
   Android-free (org.json only), in the NovaComposerDraft
   idiom: STORE_KEY "pendingCameraCapture"; Record(uri, name,
   request, ts); recordToJson/recordFromJson (empty uri reads
   as NO record); readRecord; shouldRestore(record, forRequest)
   — the only restore gate, bound to the launch request code.
2. EDITED project/src/com/nova/agent/NovaChat.kt
   (+42 lines, pure addition at 481–522, nothing else touched)
   — the ONLY store touch, beside the composer-draft wrappers:
   pendingCapture() / savePendingCapture(record) /
   clearPendingCapture() over the NovaStore root key, via
   NovaStore.mutate + saveNow.
3. EDITED project/src/com/nova/agent/NovaMainActivity.kt
   (camera section only):
   - 10156–10168: §CAMERA-FIX section note appended to the
     F-AC phase-2 finding comment.
   - 10191–10202: in startCameraCapture's MediaStore branch,
     the durable record is written (NovaChat.savePendingCapture
     with Record(uri.toString(), name, CAMERA_REQUEST, now))
     AFTER the in-memory fields are set and BEFORE
     startActivityForResult.
   - 10210–10213: the no-MediaStore-door branch clears any
     record (nothing to restore; no earlier record may stand
     for this capture).
   - 10227: the launch-failure catch clears the record with
     the pending entry it already deleted.
   - 10235–10258: handleCameraResult — doc line + head
     restructured: in-memory fields read and cleared as
     before; then the durable record is read and CLEARED
     (consume-first, before any branch); if the in-memory
     URI is empty and shouldRestore(record, CAMERA_REQUEST)
     opens, the URI is re-parsed from the record and the
     recorded name kept. Everything downstream — the cancel
     branch (pending entry deleted, silence kept), the
     IS_PENDING clear + loadAttachments success path, the
     thumbnail fallback, the hand-back note — is byte-for-byte
     the shipped code.
4. NEW tests/fixtures/CameraFixFixture.kt (223 lines,
   TEST-ONLY, does not ride) — 29 checks: pure round-trips +
   malformed/stale refusals, the pure-layer death simulation
   (record readable after the fields are gone; spent once),
   launch-order pins, handler consume-first + restore-gate +
   success-path pins, cancel-silence pins, the hand-back
   note byte pin, the manifest fence pin.

## Untouched, by the leg's fences
AndroidManifest.xml byte-identical (no new permission; the
one standing CAMERA declaration is the QR-scan road's, of
record); refusal-gate family, locks, Soul, Master Record,
payload (v11, pin f4c1f973...) byte-identical; embed set
unchanged; stamps UNCHANGED at vc219 / 15.5.127 as inherited
(this lane does not stamp — the 29 combine stamps).

## Censuses (delta vs shipped 28 named)
assets 254 (Δ0) · bridge 93 (Δ0 — no bridge door added) ·
tools 64 (Δ0) · carried source 387 (Δ+1: NovaPendingCapture.kt;
the fixture does not ride) · payload v11 pin unchanged.

## Proof
- Proof build BUILD OK (fictional signer, dummy values):
  APK 889,757,521 B, sha256
  ebe4feb276513b30e63be02d68114f606937fcf3b364bbdb0850cdfb98f99034;
  bridge census 93 PASS on the proof binary; every build.sh
  gate PASS. Logs: ~/workspace/nova-vc222/logs/build-proof.log.
- CameraFixFixture ALL PASS (29/29) — focused re-run after a
  runner-visible defect in the fixture itself (missing
  @JvmStatic on main, the standing idiom; fixed in the
  fixture, no production file touched by that fix).
- Lane runner: ALL PASS except RP-218-X1 (below).
- Freeze runner ALL PASS · Extended runner ALL PASS (with
  JAVA_TOOL_OPTIONS=-Xmx3g, the ear lane's documented heap
  note for Vc118CreatorFixture's whole-file scan of the
  868 MB payload) · Registry runner ALL PASS (after the
  named correction below) · Presence + absence ALL PASS
  (carried 387 verified from the proof APK; §CAMERA-FIX
  substance greps green).

## Named items (none caused by this delta)
- RP-218-X1 rides again: BusSync 9.1 + Vc102Link x4 — the
  five live-loopback-HTTP legs — cannot run in this
  subagent's exec context (raw loopback TCP refused by the
  sandbox gate; "loopback HTTP leg exercised: false"). They
  fail identically on the untouched base; the code they
  exercise is untouched by this delta. Owed to the parent's
  bake-time context, as the 28 combine named them.
- Registry-runner correction, named: the vc219 runner's bare
  2-arg invocations of LearnLoopFixture/LoopRecoveryFixture
  crash on args[2] (the defect the 126-final prep named).
  The vc222 copy of the runner drops those two bare lines;
  both fixtures pass in their dedicated 3-arg sections
  (LearnLoop 74/0, LoopRecovery ALL PASS — also in the lane
  runner). No fixture or production file altered.
- Disk, named: to make quota room for the proof build, the
  base tree's regenerable proof outputs were freed
  (~/workspace/nova-vc219-final/tree/build 856 MB +
  build-out 2.6 GB). The delivered 28 APK and its source
  zips stand untouched in ~/workspace/your_files; the base
  SOURCE tree is intact (it is this lane's diff baseline,
  re-verified after the free).

## Device proof owed (after build 29 ships)
Camera capture with Nova killed mid-capture (recent-apps
swipe while the camera is open) → return → the full-size
photo lands in the composer through the gallery road; a
cancel after a death return deletes the pending entry and
says nothing; the no-MediaStore-door thumbnail road
unchanged on a phone that takes it.

---

# BUILD 29 COMBINE REGISTER (vc224) — v15.5.128 / versionCode 220

Base: the SHIPPED 28 tree (~/workspace/nova-vc219-final/tree, v15.5.127 /
vc219), copied source-only (build/ and build-out/ excluded, hardlinks 0
verified both sides). Stamps: AndroidManifest.xml versionCode 219 to 220,
versionName 15.5.127 to 15.5.128 — the two stamp lines only.

THE OWNER'S TWO LAWS FOR THIS BUILD (his words, 2026-12-02, carried
verbatim):
LAW (13:55 EST): "I just want this build to have the source code replace
the old one and don't put any other stuff in my source code at all that
doesn't belong there other than what you're building — that's law"
LAW (13:56 EST): "Don't put no gates or safe guardrails that haven't
been approved by me — that's law"
Register consequence: the whole-tree diff vs shipped 28 is exactly the
four legs below and NOTHING else (16 entries, every one named in the
FREEZE-REPORT); this combine adds NO gate machinery; every gate standing
in the final source is named under GATE CENSUS below.

## LEG 1 — CAMERA FIX (frozen lane vc222, FREEZE: CLEAN 2026-12-02 13:13 EST)

Applied exactly as frozen; the joined tree's four files verified
byte-for-byte against the lane (cmp, LEG1-OK on all four):
ENTRY NovaPendingCapture.kt (NEW, production) — the pending-capture
record: one record in the NovaStore root under pendingCameraCapture
{uri, name, request, ts}; malformed or empty-uri reads as NO record;
shouldRestore is the only restore gate, bound to the launch request code.
ENTRY NovaChat.kt (modified) — +42 lines at 481-522, pure addition:
pendingCapture()/savePendingCapture()/clearPendingCapture() beside the
draft wrappers, via NovaStore.mutate + saveNow.
ENTRY NovaMainActivity.kt (modified, camera section only) — launch
writes the record BEFORE the intent fires (MediaStore branch only);
handler reads + clears the record before any branch (consume-first) and
restores URI + name through the gate when the in-memory fields are
empty, flowing into the shipped IS_PENDING-clear + loadAttachments path
unchanged; the thumbnail fallback and the failure note are byte-for-byte
the shipped code.
ENTRY tests/fixtures/CameraFixFixture.kt (NEW, test-only) — 29/29 on the
lane; re-run on the joined tree: ALL PASS.

## LEG 2 — OPENCODE, THE FULL PAIRING (owner order 2026-12-02: "Pair Nova with OpenCode too"; charter ~/workspace/nova-opencode/CHARTER.md)

ENTRY NovaOpenCodeLink.kt (NEW, production) — the link core. Pairing
intake parses a full http://<origin>/auth/connect/<code> link or a bare
code against the standing origin; loopback origins refused by name;
refusals never echo the code. Redemption at the ONE origin the link
names; a spent/expired code's 401 is named ("codes work once and live
five minutes"). The token is stored ONLY in her vault (NovaVault slot
"opencode-link", key opencodeLinkToken) through the TokenVault seam;
the root record holds token-free state only (paired, origin, pcName,
road, designated session, the two switches, honesty fields, seen ring,
standing asks). The server password never crosses and is never asked.
Roads: tailnet (.ts.net / 100.64/10), LAN (private + .local), remote
tunnel (anything else) — the origin is the one the pairing minted.
CONNECTION HONESTY: doorState is NOT_PAIRED / PAIRED / CONNECTED;
CONNECTED only after paired + the vault token accepted + GET /api/info
answering live; a 401 on the info probe is named as the PC signing every
session out (the upstream revocation truth); "paired, not reachable" is
a sayable state. Parsers tolerate the v2 data envelope; message reads
try /api/session/<id>/message first and the legacy /session/<id>/message
only on a 404. Parts parse from the server's own records (ToolPart
name/state/input/output/title/times, step-start/step-finish, subtask);
a user message reads complete by nature, an assistant message when its
info names a completion or a step-finish part stands.
ENTRY NovaOpenCodeSeat.kt (NEW, production) — the seat. Speaker
"opencode" in her group room, fronting the designated session (default:
the newest non-child session). The seat never authors locally: room
lines land only through NovaGroupChat.appendOpenCodeArrival from the
server's records (append() refuses the speaker outright). Rendering:
a tool step lands only when it settles (completed/error), text only
when its message reads complete, subtasks at first sight, one finish
line per completed assistant message from its own info (cost/tokens);
running steps show in the door's live line only. LANDING STAMPS (found
by OpenCodeLinkFixture on the joined tree, fixed in this leg): the
room's notes are one per (timestamp, speaker) — noteFor m-<ts>-<slug> —
so a message's lines share its created time PLUS each line's ordinal
inside the message (distinct notes, the message's own order, its own
time); standing asks land at nowMs + the landing ordinal of the poll.
The room's design is untouched. FOLLOW: the designated session's SSE
stream (GET /api/session/<id>/event) held from the room surface; events
are triggers only — the seat re-reads the session's messages (asks
re-read at once, other events throttled at 2 s), one final re-read when
the stream ends, the end named in the journal; if the stream cannot
hold, the room's refresh re-reads are the bounded watch — never faked
as live. STEER: a room line addressed to the seat (opens with
"opencode", optional @, then ':', ',', or whitespace; a longer word
does not address it) crosses as a prompt (POST /api/session/<id>/prompt,
body {"text": his words verbatim}, queued-not-blocking) while BOTH
switches stand; a STOP-pending turn refuses by name before any request.
INTERRUPT: POST /api/session/<id>/interrupt; fired by the door's button
and by NovaChat.requestStop's fan-out while the seat reads the session
executing. ANSWERS: permission replies (once / always / reject) and
question answers cross ONLY from the door's answer cores, carrying HIS
tap / HIS typed words verbatim; the watch/follow/render/steer machinery
never calls them (fixture grep-pinned: exactly one call site per reply
path, inside its answer core). "always" is labelled in the door as
saving a standing permission on the PC.
ENTRY NovaSettingsOpenCode.kt (NEW, production) — the door in
Settings › Link, below the Maus door, in the Maus door's idiom: status
+ Check now; the paste intake while unpaired; the two never-merged
switches ("OpenCode in the group", "Steering from the room"), both
default OFF — pairing alone opens nothing; the designated-session
section (read now, session list + switch); the standing-asks section
("OpenCode is asking — your call": Allow once / Always allow / Reject
per permission; his typed answer + Send / Refuse per question); Stop
and unpair (Interrupt button; unpair danger button; the revocation
truth in muted text: no per-device sign-out exists upstream — changing
the PC's server password signs every paired session out).
ENTRY NovaVault.kt (modified) — KEY_SLOTS += "opencode-link" to
"opencodeLinkToken" (after "maus-deploys"); SLOT_LABELS +=
"opencode-link" to "OpenCode link" (after "pc-link").
ENTRY NovaGroupChat.kt (modified) — SPEAKER_OPENCODE = "opencode";
colour 0x7A8699 (slate; distinct from nova blue, maus gold, pc teal,
you grey); nameFor "OpenCode"; participants() gains a third parameter
opencodeSeat (default false — existing calls resolve unchanged);
append() refuses the speaker; appendOpenCodeArrival is the one landing
door; opencodeConnected / opencodeStateLine in the maus idiom.
ENTRY NovaSettingsLink.kt (modified) — NovaSettingsOpenCode.section
called after NovaSettingsMaus.section.
ENTRY NovaChat.kt (modified, leg-2 part) — requestStop fans out to
NovaOpenCodeSeat.interruptAsync() when the seat reads a session
executing (the BUILD 87 PART 2 fan-out precedent); postGroupMessage
steers an addressed line after the Maus crossing block.
ENTRY NovaMainActivity.kt (modified, leg-2 part) — the group panel
seats OpenCode while its switch stands; the room refresh kicks the
follow; the roster gains opencodeStateLine.
ENTRY tests/fixtures/OpenCodeLinkFixture.kt (NEW, test-only) — fake
ports only (in-memory transport + stream; NO sockets, deliberately
avoiding the RP-218-X1 loopback trap); fabricated values only. Covers
intake, redemption incl. spent-code 401, token-storage shape (token +
origin only; the token never in the root JSON), honesty states, the
switches' independence, watch rendering from recorded API payloads,
the seen ring, seat non-authorship, the follow's trigger discipline,
the address rule, steering addressed to the designated session only,
the interrupt verb, approval/question surfacing with NO self-answer
path (grep-proven), and the wiring pins (the absent verbs, the door,
the vault slot, the stamps).
DECISIONS OF THIS LEG, NAMED: (a) NO chat tool door — not in the
owner's eight items; tools stay 64, bridge stays 93 (LAW 18). (b) BOTH
switches exist separately and default OFF (charter §6: pairing alone
opens nothing). (c) NO Port interface in the seat — no pre-existing
room contract names OpenCode; the cores take the transport directly,
as the Maus live road does. (d) QR SCAN IS NOT IN 29 — the shipped
scanner is a self-contained NovaLink-specific flow; generalizing it is
its own cut (Maus Build A shipped paste-only on the same precedent);
paste link + bare code ship. (e) The history endpoint is not built —
the event stream + message re-reads carry the design. (f) Endpoint
pins follow the charter's documented surface of 2026-12-02; the
alternate observed permission-reply path (POST
/api/permission/{requestID}/reply, session-less) and the
question-reply body shape are named as device-proof re-pin candidates,
per charter §9.

## LEG 3 — FACE FIX (owner order 2026-12-02 14:29 EST: "My logo the very first one should only come out till the first message. And the second one remove it. The chat bar should be in the middle of the screen until I send the first message")

IDENTITIES, NAMED: the FIRST logo is the header mark — the ImageView in
the top bar's centre frame, 68dp, asset nova-header-mark.png, tap opens
her cabinet. The SECOND logo was the opening banner's hero —
NovaUi.logoTile(this, 72, 20), a 72dp tile at radius 20 above "Nova AI"
+ the greeting. NovaLogin.kt's own logoTile (login screen) is not in
the chat face and is untouched.
ENTRY NovaOpeningFace.kt (NEW, production) — the pure state rule:
state(onChat, chatEmpty) — opening = onChat && chatEmpty; the mark is
SHOWN while opening, its SEAT HELD after the first message, GONE off
chat; heroBuilt = false ALWAYS; banner shown while opening; the bar
centred while opening. Nothing latches — returning to a fresh chat
restores the opening whole.
ENTRY NovaMainActivity.kt (modified, leg-3 part) — refreshOpeningFace
decides through NovaOpeningFace.state (banner via face.bannerShown,
the opening spacer's weight via face.barCentered, the mark via the new
applyOpeningMark); show()'s mark line decides the same way; the banner
hero tile's construction is DELETED (a removal comment names the tile:
72dp, radius 20); the under-logo zone's logoUp read is decoupled to
the mark's SEAT standing (visibility != GONE).
DECISIONS OF THIS LEG, NAMED: (a) The mark retires as INVISIBLE, not
GONE — gone from sight, its seat and the bar's 84dp height held, so
every seat derived from the bar's height (the under-logo zone, the
overlay inset, the menu card) stands exact. (b) The zone's logoUp term
reads the seat, not the drawing — keying it off the mark being drawn
would have killed the up-top working line during every job in a
non-empty chat; with the seat-standing read, the zone's behaviour is
byte-for-byte the shipped behaviour in every pre-29 state. The
standing opening machinery (refreshOpeningFace + the opening spacer,
owner order 2026-11-24) already centred the bar on the fresh chat; this
leg keeps that whole and changes only the two logos' standing.
ENTRY tests/fixtures/FaceFixFixture.kt (NEW, test-only) — the state
rule (fresh chat: one logo + centred bar + hero never built; after the
first message: logo gone + seat held + bar at bottom; returning to a
fresh chat restores the opening whole; off chat: nothing) + wiring
pins (no logoTile( stands in the activity; the zone reads the seat;
the banner still builds "Nova AI" + the greeting). ALL PASS, 26 checks.

## LEG 4 — FOLD TAP FIX (owner order 2026-12-02 14:44 EST, device report on shipped 28: tapping a step does not fold it — the tap does not take)

DIAGNOSIS (against the shipped 28 source, every link traced): the tap
handler stands (NovaStepsView.kt row listener, set exactly when the
chevron draws); the toggle flips the one expansion set
(toggleRailLine, NovaMainActivity.kt); BOTH version computations fold
railExpansionStamp (§FOLD-FIX, RP-218-F1); the list model's diff turns
a stamp-only flip into a Change op for the live STEPS item and the
settled MESSAGE item alike — re-proven end-to-end this combine with
production-minted records (FoldTapFixture's chain legs, and a
throwaway probe before them); the shipped BINARY is faithful (dexdump:
railExpansionStamp invoked from exactly 2 sites, toggleRailLine from
exactly 2). The chain is complete and correct at every link the
workshop can exercise. THE LEG THAT DOES NOT HOLD ON HIS PHONE IS THE
DELIVERY: in the shipped railView the breakdown's standing is decided
ONLY AT BIND TIME, so the tap's whole effect rides on a full chat-list
reconcile repainting the row — the one leg no workshop proof ever
exercised, and the leg his device proves does not deliver.
ENTRY NovaStepsView.kt (modified) — the smallest cut that makes the
tap itself fold: the breakdown build moves into one local
buildBreakdown() (the shipped build verbatim — flat plain text, no
bubble, owner 2026-12-01; the thumbnail strip and text lines as
shipped); bind still builds + adds it when the record reads expanded;
the row's tap NOW also folds its own row in place — flips foldOpen,
builds the breakdown lazily on first open, toggles its standing,
turns the chevron — and STILL calls onToggle(line.id), so the set +
stamp remain the record and the two always agree (a rebind re-derives
foldOpen from the set). Live and settled alike; never-opened lines
cost exactly the shipped build. The settled form otherwise stands
untouched: per-tool dropdowns, the per-step spinner, the pace, the
substance line.
ENTRY tests/fixtures/FoldTapFixture.kt (NEW, test-only) — the pure
chain with production records (formation, tap arithmetic, the stamp,
Change ops for the live STEPS item and the settled MESSAGE item), the
fold inside a live job's repaint stream (a step settles and another
lands between the taps; the fold survives formation and folds back
exactly), and the wiring pins (buildBreakdown, the in-place flip, the
visibility toggle, the chevron turn, onToggle still called, the record
road standing). ALL PASS, 19 checks.

## GATE CENSUS OF THE FINAL TREE (the owner's no-unapproved-gates law)

This combine adds NO gate machinery: no gate file appears anywhere in
the 16-entry diff register. Every gate standing in the final source,
named, each byte-identical to shipped 28 (cmp-verified): NovaGate.kt,
NovaSwarmGate.kt, NovaPromotionGate.kt, NovaBlockerLog.kt,
NovaSelfMaintain.kt (refuseOwnPackage stands at count 2 — the presence
pin), NovaSelfMaintainDoor.kt, NovaWatchdogGuard.kt (the owner's own
machinery, ordered out by him as its author 2026-11-30; the cut rides
the stopped step and stands unexecuted), NovaWatchdogLog.kt. The
refusal family stands recorded as never his order, never approved by
him; the lift stands ordered and unexecuted. The locks stand untouched:
the money lock (no tool moves money; finance read-only) and the
account lock (NovaLogin.kt). The OpenCode fences are the charter's,
shown to him and ordered by him: his authorization per road (the two
switches), STOP over the road, the money lock, the host holding no
keys of hers, approvals and questions answered by HIM alone.

## NAMED ABSENCES (verified in the proof road, not just unbuilt)

ABSENT the API's shell verb, command verb, and revert verb — direct-PC
command surfaces beyond the pairing; grep-verified over the leg-2
production files and the carried bundle (OpenCodeLinkFixture wiring
pins + the presence proof's absence greps).
ABSENT QR scan intake for OpenCode pairing (paste link + bare code
ship; see leg 2 decision (d)).
ABSENT a chat tool door over OpenCode (tools 64, delta 0; bridge 93,
delta 0 — see leg 2 decision (a)).
ABSENT a Port contract in the OpenCode seat (leg 2 decision (c)).
OWED RP-218-X1: the five live-loopback fixture legs (BusSync 9.1 +
Vc102Link x4) cannot run in any workshop context (the sandbox refuses
loopback connections outright); every logic leg passes; the parent
runs them in the bake-time context, as for 126 and 28.
PRE-EXISTING ElevenLabsVoiceFixture W13 (51/52): reads
assets/docs/product/voice.md, removed with the documents library by
the owner's ruling; fails identically on the untouched base; named,
not fixed over (LAW 18).

## LEG 5 — THE CONNECTION PAGE, STRIPPED TO THREE DOORS (owner order 2026-12-02 15:19 EST: "Take everything out and it should be nothing but mausbot link and opencode link — and tailscale link")

ENTRY NovaSettingsLink.kt (modified, leg-5 part) — linkPage now
renders exactly three doors in his order and nothing else:
NovaSettingsMaus.section, NovaSettingsOpenCode.section, then this
file's own Tailscale door. REMOVED from the page: the intro paragraph
("One connection: Nova on this phone…"), the Status section as a
separate block (the Tailscale door carries its one status line), the
"Pair with your computer" heading and its essay, the "Rescue — if
scanning does not work" section whole (heading + prose; its intake —
the paste field and the photo button — stands in the Tailscale door
as the door's own intake), the paired "Your computer" heading and
"Paired with host:port" line, the Unpair heading and its prose, and
the "How this connection works" section with its three paragraphs.
The Tailscale door keeps: heading "Tailscale link" (his name for the
road), ONE status line (NovaLink.statusText), Check now, the scan /
paste / photo intake with the result line, and the paired buttons
(Check connection, Connect / Disconnect, Unpair). unpair() is
unchanged.
ENTRY NovaSettingsMaus.kt (modified, leg-5 part) — the door's heading
is now "MausBot link" (his name for it). REMOVED: the explainer
paragraph under the heading ("OpenMausBot is the bot host…"), the
"Pair with OpenMausBot" sub-heading and its how-to paragraph, the
relay-only muted note under the intake (a relay-only link's refusal
is named by the pair core's own report when it happens), the "The
roads" and "Who the room talks to" and "Stop and unpair"
sub-headings, the approvals explainer, and the unpair prose. KEPT,
whole: the status line + Check now, the paste intake + Pair button +
result line, the two switches unmerged, the designated-bot line +
fleet read + bot buttons, the standing approvals (prompt + his typed
answer + Send), Interrupt, Unpair.
ENTRY NovaSettingsOpenCode.kt (modified, leg-5 part) — the door's
heading is now "OpenCode link". REMOVED: the explainer paragraph
under the heading ("OpenCode is the coding agent…"), the "Pair with
OpenCode" sub-heading and its how-to paragraph, the loopback muted
note under the intake (a loopback link's refusal is named by the
pair core's own report), "The roads" and "Which session the seat
fronts" and "Stop and unpair" sub-headings, and the asks explainer.
KEPT, whole: the status line + Check now, the paste intake + Pair
button + result line, the two switches unmerged, the designated
session's state lines + Read the session now + the session list, the
standing asks with his three taps / his typed answers, Interrupt,
Unpair — and the revocation truth as one muted line at the Unpair
button (it is the fact he needs at that tap: upstream has no
per-device sign-out; the register names it kept on that ground).
The doors' machinery is untouched by this leg — NovaLink,
NovaMausLink, NovaOpenCodeLink, the vault slots and the seats stand
byte-for-byte as legs 1-4 left them; no door borrows another's state.
ENTRY tests/fixtures/ConnectionPageFixture.kt (NEW, test-only) —
the census pins: the page renders the three doors in his order
(source order of the three calls); the three headings by name; the
removed furniture absent by name (the How-this-connection-works
section, the Rescue section, the intro essay, the doors' explainer
paragraphs and label sections); and each door's working furniture
standing (status seam, intake, redemption call, both switches).

## LEG 6 — EMBEDDED LINKS, AUTOMATIC LINK-UP (owner order 2026-12-02 15:19 EST: "Embedded the links so it automatically link up")

ENTRY project/AndroidManifest.xml (modified, leg-6 part; the file
already stands in this register for the leg stamps) — NovaMainActivity
gains a VIEW intent filter for the Maus pairing scheme:
openmausbot, host "pair", BROWSABLE + DEFAULT. Tapping a Maus pairing
link anywhere on the phone now opens Nova into the MausBot door.
This registration lifts the Maus charter's F5 hold on new manifest
schemes, on the owner's word today, and the register names the lift.
NO filter stands for the OpenCode connect path, honestly and by
name: the connect link is an http(s) URL on an arbitrary origin (his
PC's tailnet, LAN, or tunnel host), Android matches paths only under
a named host, and no truthful app-link claim exists for it — a
comment in the manifest says exactly this at the filter. OpenCode's
embedded roads are the share sheet and the door's paste field.
ENTRY NovaLinkIntake.kt (NEW, production) — the pure recognizer.
classify(text) reads the WHOLE handed text (trimmed): an
openmausbot://pair link is MAUS; an http(s) link containing
/auth/connect/ is OPENCODE; a NOVA1- code is TAILSCALE; anything
else does not classify — a link buried in prose stays a chat
message on the vc117 road, and a bare OpenCode code does not
classify (opaque until the door reads it against a standing
origin). Classification is shape only; redemption is each door's
own core, with its own honesty.
ENTRY NovaMainActivity.kt (modified, leg-6 part) — the intake
routing, in the vc117 mould. takePairLink reads an ACTION_VIEW
intent's openmausbot data; a cold start holds it in pendingPairLink
beside pendingSharedText, delivered at buildFace by
deliverPendingPairLink; a warm tap arrives in onNewIntent (held at
the account gate exactly like a share). Shared text now delivers
through deliverSharedTextNow: classify first — a found link routes
via routeIncomingPair (the Connection page opens; the door takes
the payload) and never becomes a chat message; anything else takes
the vc117 sendUser road whole. routeIncomingPair hands MAUS to
NovaSettingsMaus.acceptIncoming, OPENCODE to
NovaSettingsOpenCode.acceptIncoming, TAILSCALE to
NovaSettingsLink.acceptIncomingCode.
ENTRY NovaSettingsMaus.kt (modified, leg-6 part) — the Pair button's
redemption is extracted as the one redeem() road, and
acceptIncoming(act, raw) runs it on arrival: the link is in the
door's draft, "Pairing…" shows, and the core's report — paired,
spent, refused, in its own plain words — lands in the door's
message line. The one-time credential is spent by the redemption,
exactly as the paste spends it.
ENTRY NovaSettingsOpenCode.kt (modified, leg-6 part) — the same
shape: redeem() extracted, acceptIncoming(act, raw) redeems a
shared connect link on arrival; a spent code's report names that
pairing codes work once and live five minutes.
ENTRY NovaSettingsLink.kt (modified, leg-6 part) —
acceptIncomingCode(raw) stands a shared NOVA1- code in the
Tailscale door's field with its arrival line, ready to pair: his
tap on Pair with this code completes it. (The order's own words
divide the roads so: the MausBot and OpenCode links REDEEM on
arrival; her own code lands READY TO PAIR. The register keeps the
division by name.)
ENTRY tests/fixtures/EmbeddedLinkFixture.kt (NEW, test-only) —
fake ports only. The recognizer's pins (each shape verbatim, the
near-misses, the whole-text rule, the bare-code non-classify); the
manifest pins (the scheme registration, the standing share filter,
the absent app-link claim); the Maus redemption through the pair
core (token to the vault, the root records the pairing, the
redemption crossed at /api/pair) and its spent refusal named; the
OpenCode redemption through its pair core (token + origin only —
the token nowhere in the root record) and its spent report naming
that codes work once; the activity + door wiring pins.
KEPT AS FALLBACK, BY THE ORDER'S OWN WORDS: all three doors keep
their paste fields — embedded is the fast road, not the only road.
HONESTY, WHOLE: an auto-redeemed link that arrives spent, expired,
or refused SAYS SO in its door in plain words (the cores' reports,
shown verbatim); CONNECTED still stands only on each road's own
live proof.

# DISPOSITIONS — vc230 appendix (build 33, v15.5.132, vc224)

This lane carries the vc92 skills-library dispositions record above
unchanged (the shipped skills library is byte-identical to the
build-32 base; the 250-line count and the (a)/(b) name sets are
guarded by Vc92SkillsFixture). Lane-layout note: this lane's tree
IS the lane root (the base tree's contents were copied directly
into ~/workspace/nova-vc230), so the fixture's "beside the lane
tree" path resolves to ~/workspace/DISPOSITIONS.md — a symlink
there points at this file, keeping the record in the lane.
Runner adaptations of record for this lane: every deleted
before-tree base arg in the lane + registry runners is re-pointed
at the frozen base of record (~/workspace/nova-vc227/tree);
OverlayFixture's args[3] (124-final tree, deleted) is dropped —
its check runs only when args[3] is present. The five historical
before-pins whose before-trees were deleted on the owner's order
(StopFix base-was-blind, HomeGate base-ungated, CloneTell
base124-lacked-tell, FacePackage base124-lacked-package, Overlay
base-dress-was-bare + base-bar-was-in-column) cannot be re-proven
by any surviving tree; their tree-side pins stand green.

---

## ADDENDUM (2026-12-22): the post-vc209 shipped skills — provisionally dispositioned (a)

The vc209-era PART ONE records 192 shipped + 58 Muse = 250 dispositions.
The authorized tree's shipped library now stands at 138 SKILL.md files;
twelve of them post-date the vc209 register. Each was ADDED TO THE
SHIPPED LIBRARY by the owner's own commits (listed per skill below) —
the strongest available evidence of the owner's disposition: a skill
the owner ships into assets/skills/, runnable on her final toolset,
with its procedure rewritten to her tools, is disposition (a)
RUNNABLE AS HERS by the owner's own act. Recorded as PROVISIONAL
(a) — the owner's next word outranks this record (RANK law);
nothing here invents a runtime she does not have.

- `diagram-design` (creative) — (a) PROVISIONAL, evidenced by 36632bf Add automatic inline diagram design guidance (the owner shipped it into the library).
- `ui-design` (creative) — (a) PROVISIONAL, evidenced by b530c34 Add design skills and reliable phone workflows (the owner shipped it into the library).
- `rcs-frontend` (creative) — (a) PROVISIONAL, evidenced by b530c34 (the owner shipped it into the library).
- `ux-usability-foundations` (creative) — (a) PROVISIONAL, evidenced by b530c34 (the owner shipped it into the library).
- `ui-visual-composition` (creative) — (a) PROVISIONAL, evidenced by b530c34 (the owner shipped it into the library).
- `appllama-app-design` (creative) — (a) PROVISIONAL, evidenced by b530c34 (the owner shipped it into the library).
- `ui-animation` (creative) — (a) PROVISIONAL, evidenced by b530c34 (the owner shipped it into the library).
- `frontend-design` (creative) — (a) PROVISIONAL, evidenced by b530c34 (the owner shipped it into the library).
- `adaptive-runtime-memory` (nova) — (a) PROVISIONAL, evidenced by ed386cf Prepare vc315 phone terminal source and adaptive memory skill (the owner shipped it into the library).
- `watch` (media) — (a) PROVISIONAL, evidenced by the owner request to add the Claude Code watch skill to all repos.
- `youtube-powerful-10` (nova) — (a) PROVISIONAL, evidenced by a4e9c59 Bundle YouTube Powerful 10 guidance in Nova and verify vc323 (the owner shipped it into the library).
- `source-graph-documents` (nova) — (a) PROVISIONAL, evidenced by 34995e3 Keep Nova vault indexed offline and auto-sync when enabled (the owner shipped it into the library).

 census note: the vc92 fixture's shipped-library census now reads 138;
 the 3 AgentMail-era skills (accounts-and-mail, customer-outreach,
 email-inbox-triage) left with 868a776 and are recorded absent in
 nova-skills-index.json's absentFromRepo field of record.

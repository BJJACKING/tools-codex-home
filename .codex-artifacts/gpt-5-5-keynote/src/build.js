/** @jsxRuntime automatic */
/** @jsxImportSource @oai/artifact-tool/presentation-jsx */

import {
  Presentation,
  PresentationFile,
  column,
  row,
  grid,
  layers,
  panel,
  text,
  rule,
  fill,
  fixed,
  hug,
  wrap,
  fr,
  auto,
} from "@oai/artifact-tool";
import { paint } from "@oai/artifact-tool/presentation-jsx";
import { mkdir, writeFile } from "node:fs/promises";
import { fileURLToPath } from "node:url";
import path from "node:path";

const SLIDE = { width: 1920, height: 1080 };

const colors = {
  ink: "#111318",
  muted: "#5E6675",
  paper: "#F6F3ED",
  panel: "#FFFFFF",
  dark: "#10151F",
  dark2: "#171E2B",
  cyan: "#7ED7F7",
  cyan2: "#D9F5FF",
  coral: "#FF8E6E",
  coral2: "#FFE2D8",
  lime: "#B7E36A",
  lime2: "#EDF9D5",
  gold: "#F1C56A",
  gold2: "#FFF0CB",
  line: "#D8DDE6",
};

const sourceLine = (value, color = colors.muted) =>
  text(value, {
    name: `source-${value.slice(0, 20)}`,
    width: fill,
    height: hug,
    style: { fontSize: 11, color },
  });

const titleStack = (title, subtitle, color = colors.ink, maxWidth = 1320) =>
  column(
    { name: `title-${title}`, width: fill, height: hug, gap: 16 },
    [
      text(title, {
        name: `headline-${title}`,
        width: fill,
        height: hug,
        style: { fontSize: 58, bold: true, color },
      }),
      text(subtitle, {
        name: `subtitle-${title}`,
        width: wrap(maxWidth),
        height: hug,
        style: { fontSize: 24, color },
      }),
    ],
  );

const chip = (label, bg, fg = colors.ink) =>
  panel(
    {
      name: `chip-${label}`,
      width: hug,
      height: hug,
      padding: { x: 18, y: 12 },
      fill: paint(bg),
    },
    text(label, {
      name: `chip-text-${label}`,
      width: hug,
      height: hug,
      style: { fontSize: 18, bold: true, color: fg },
    }),
  );

const noteCard = (title, body, accent, bg) =>
  panel(
    {
      name: `card-${title}`,
      width: fill,
      height: fill,
      padding: 24,
      fill: paint(bg),
    },
    column(
      { name: `card-col-${title}`, width: fill, height: fill, gap: 12 },
      [
        text(title, {
          name: `card-title-${title}`,
          width: fill,
          height: hug,
          style: { fontSize: 24, bold: true, color: colors.ink },
        }),
        rule({ name: `card-rule-${title}`, width: fixed(88), stroke: accent, weight: 4 }),
        text(body, {
          name: `card-body-${title}`,
          width: fill,
          height: hug,
          style: { fontSize: 19, color: colors.ink },
        }),
      ],
    ),
  );

const metricCard = (label, current, previous, accent, bg) =>
  panel(
    {
      name: `metric-${label}`,
      width: fill,
      height: fill,
      padding: 24,
      fill: paint(bg),
    },
    column(
      { name: `metric-col-${label}`, width: fill, height: fill, gap: 10 },
      [
        text(label, {
          name: `metric-label-${label}`,
          width: fill,
          height: hug,
          style: { fontSize: 20, bold: true, color: colors.ink },
        }),
        text(current, {
          name: `metric-current-${label}`,
          width: fill,
          height: hug,
          style: { fontSize: 52, bold: true, color: accent },
        }),
        text(`GPT-5.4: ${previous}`, {
          name: `metric-previous-${label}`,
          width: fill,
          height: hug,
          style: { fontSize: 18, color: colors.muted },
        }),
      ],
    ),
  );

const matrixCell = (title, body, bg) =>
  panel(
    {
      name: `matrix-${title}`,
      width: fill,
      height: fill,
      padding: 24,
      fill: paint(bg),
    },
    column(
      { name: `matrix-col-${title}`, width: fill, height: fill, gap: 10 },
      [
        text(title, {
          name: `matrix-title-${title}`,
          width: fill,
          height: hug,
          style: { fontSize: 22, bold: true, color: colors.ink },
        }),
        text(body, {
          name: `matrix-body-${title}`,
          width: fill,
          height: hug,
          style: { fontSize: 18, color: colors.ink },
        }),
      ],
    ),
  );

const lightRoot = (content) =>
  panel(
    {
      name: "light-root",
      width: fill,
      height: fill,
      padding: 0,
      fill: paint(colors.paper),
    },
    content,
  );

const darkRoot = (content) =>
  panel(
    {
      name: "dark-root",
      width: fill,
      height: fill,
      padding: 0,
      fill: paint(colors.dark),
    },
    content,
  );

const presentation = Presentation.create({ slideSize: SLIDE });

const saveBlob = async (blob, targetPath) => {
  if (typeof blob.save === "function") {
    await blob.save(targetPath);
    return;
  }
  const buffer = Buffer.from(await blob.arrayBuffer());
  await writeFile(targetPath, buffer);
};

{
  const slide = presentation.slides.add();
  slide.compose(
    darkRoot(
      grid(
        {
          name: "cover-grid",
          width: fill,
          height: fill,
          columns: [fr(1.05), fr(0.95)],
          rows: [auto, auto, fr(1), auto],
          columnGap: 48,
          rowGap: 24,
          padding: { x: 88, y: 72 },
        },
        [
          text("OPENAI RELEASE BRIEF", {
            name: "cover-kicker",
            width: fill,
            height: hug,
            style: { fontSize: 18, bold: true, color: colors.cyan },
          }),
          text("Published April 23, 2026. API update on April 24, 2026.", {
            name: "cover-date",
            width: fill,
            height: hug,
            style: { fontSize: 18, color: "#A6B1C4" },
          }),
          column(
            { name: "cover-left", width: fill, height: hug, gap: 18, columnSpan: 2 },
            [
              text("GPT-5.5", {
                name: "cover-title",
                width: fill,
                height: hug,
                style: { fontSize: 112, bold: true, color: "#F7FAFC" },
              }),
              text("A new class of intelligence for real work", {
                name: "cover-subtitle",
                width: wrap(920),
                height: hug,
                style: { fontSize: 34, color: "#D5DCE8" },
              }),
            ],
          ),
          column(
            { name: "cover-summary", width: fill, height: hug, gap: 18 },
            [
              text(
                "OpenAI positions GPT-5.5 as a model that understands intent faster, carries more of the task itself, and preserves GPT-5.4-class latency while improving capability and token efficiency.",
                {
                  name: "cover-summary-body",
                  width: fill,
                  height: hug,
                  style: { fontSize: 24, color: "#EEF2F8" },
                },
              ),
              row(
                { name: "cover-chips", width: fill, height: hug, gap: 12 },
                [
                  chip("Agentic coding", colors.cyan2),
                  chip("Computer use", colors.coral2),
                  chip("Knowledge work", colors.lime2),
                ],
              ),
            ],
          ),
          panel(
            {
              name: "cover-stat-panel",
              width: fill,
              height: fill,
              padding: 28,
              fill: paint(colors.dark2),
            },
            column(
              { name: "cover-stat-col", width: fill, height: fill, gap: 12 },
              [
                text("What the article emphasizes", {
                  name: "cover-stat-title",
                  width: fill,
                  height: hug,
                  style: { fontSize: 22, bold: true, color: "#F7FAFC" },
                }),
                text("82.7%", {
                  name: "cover-stat-main",
                  width: fill,
                  height: hug,
                  style: { fontSize: 76, bold: true, color: colors.cyan },
                }),
                text("Terminal-Bench 2.0 accuracy", {
                  name: "cover-stat-label",
                  width: fill,
                  height: hug,
                  style: { fontSize: 22, color: "#D5DCE8" },
                }),
                text("Same GPT-5.4 per-token latency in real-world serving, while completing the same Codex tasks with significantly fewer tokens.", {
                  name: "cover-stat-copy",
                  width: fill,
                  height: hug,
                  style: { fontSize: 19, color: "#A6B1C4" },
                }),
              ],
            ),
          ),
          sourceLine(
            "Source: OpenAI, Introducing GPT-5.5, openai.com/index/introducing-gpt-5-5/.",
            "#93A0B5",
          ),
        ],
      ),
    ),
    { frame: { left: 0, top: 0, width: SLIDE.width, height: SLIDE.height }, baseUnit: 8 },
  );
}

{
  const slide = presentation.slides.add();
  slide.compose(
    lightRoot(
      grid(
        {
          name: "thesis-grid",
          width: fill,
          height: fill,
          columns: [fr(1), fr(1)],
          rows: [auto, fr(1), auto],
          columnGap: 36,
          rowGap: 28,
          padding: { x: 88, y: 68 },
        },
        [
          titleStack(
            "The article's core claim",
            "GPT-5.5 is presented as a more autonomous model for coding, professional work, computer use, and early scientific research.",
          ),
          text("Release framing", {
            name: "thesis-right-kicker",
            width: fill,
            height: hug,
            style: { fontSize: 22, bold: true, color: colors.coral },
          }),
          column(
            { name: "thesis-left", width: fill, height: fill, gap: 22 },
            [
              noteCard(
                "Understands intent faster",
                "OpenAI says GPT-5.5 gets to the real objective sooner, even when the request is messy or multi-part.",
                colors.cyan,
                colors.panel,
              ),
              noteCard(
                "Carries more work itself",
                "The model is described as planning, using tools, checking its work, navigating ambiguity, and staying on task longer without step-by-step supervision.",
                colors.coral,
                colors.panel,
              ),
            ],
          ),
          column(
            { name: "thesis-right", width: fill, height: fill, gap: 22 },
            [
              noteCard(
                "Higher capability without slower serving",
                "The article says GPT-5.5 matches GPT-5.4 per-token latency in serving while operating at a higher intelligence level.",
                colors.lime,
                colors.panel,
              ),
              noteCard(
                "Token efficiency matters",
                "OpenAI explicitly claims GPT-5.5 uses significantly fewer tokens for the same Codex tasks, improving both cost and throughput.",
                colors.gold,
                colors.panel,
              ),
            ],
          ),
          sourceLine(
            "Key source statements: article lines 44-49 and 189-196 on OpenAI's official release page.",
          ),
        ],
      ),
    ),
    { frame: { left: 0, top: 0, width: SLIDE.width, height: SLIDE.height }, baseUnit: 8 },
  );
}

{
  const slide = presentation.slides.add();
  slide.compose(
    lightRoot(
      grid(
        {
          name: "capability-grid",
          width: fill,
          height: fill,
          columns: [fr(1), fr(1)],
          rows: [auto, fr(1), fr(1), auto],
          columnGap: 28,
          rowGap: 22,
          padding: { x: 88, y: 68 },
        },
        [
          titleStack(
            "Where GPT-5.5 is supposed to be stronger",
            "The article spreads the story across four domains and supports each one with concrete examples or evals.",
          ),
          text("Concrete examples from the release", {
            name: "capability-kicker",
            width: fill,
            height: hug,
            style: { fontSize: 22, bold: true, color: colors.cyan },
          }),
          matrixCell(
            "Agentic coding",
            "Terminal-Bench 2.0: 82.7%. SWE-Bench Pro: 58.6%. The article emphasizes implementation, refactors, debugging, testing, validation, and longer-horizon engineering autonomy.",
            colors.cyan2,
          ),
          matrixCell(
            "Knowledge work",
            "OpenAI says GPT-5.5 is better at producing documents, spreadsheets, and slide presentations. More than 85% of OpenAI reportedly uses Codex every week across functions.",
            colors.coral2,
          ),
          matrixCell(
            "Computer use and tools",
            "The release highlights screen understanding, clicking, typing, interface navigation, and moving across tools. OSWorld-Verified reaches 78.7%.",
            colors.lime2,
          ),
          matrixCell(
            "Scientific research",
            "Examples include analyzing a 62-sample, 28,000-gene dataset and building an algebraic-geometry app from one prompt in 11 minutes.",
            colors.gold2,
          ),
          sourceLine(
            "Sources: article sections on Model capabilities, Knowledge work, and Scientific research; lines 230-243 and 249-268.",
          ),
        ],
      ),
    ),
    { frame: { left: 0, top: 0, width: SLIDE.width, height: SLIDE.height }, baseUnit: 8 },
  );
}

{
  const slide = presentation.slides.add();
  slide.compose(
    lightRoot(
      grid(
        {
          name: "bench-grid",
          width: fill,
          height: fill,
          columns: [fr(1), fr(1), fr(1)],
          rows: [auto, fr(1), fr(1), auto],
          columnGap: 24,
          rowGap: 24,
          padding: { x: 88, y: 68 },
        },
        [
          titleStack(
            "Selected benchmark snapshot",
            "A compact read of the strongest numbers in the release, comparing GPT-5.5 with GPT-5.4.",
          ),
          text("All values below come from the official evaluation tables in the article.", {
            name: "bench-kicker",
            width: fill,
            height: hug,
            style: { fontSize: 20, color: colors.coral },
          }),
          metricCard("Terminal-Bench 2.0", "82.7%", "75.1%", colors.cyan, colors.panel),
          metricCard("GDPval (wins or ties)", "84.9%", "83.0%", colors.coral, colors.panel),
          metricCard("OSWorld-Verified", "78.7%", "75.0%", colors.lime, colors.panel),
          metricCard("BrowseComp", "84.4%", "82.7%", colors.gold, colors.panel),
          metricCard("Tau2-bench Telecom", "98.0%", "92.8%", colors.cyan, colors.panel),
          metricCard("FrontierMath Tier 1-3", "51.7%", "47.6%", colors.coral, colors.panel),
          sourceLine(
            "Selected evals: Terminal-Bench 2.0, GDPval, OSWorld-Verified, BrowseComp, Tau2-bench Telecom, FrontierMath Tier 1-3. Official OpenAI release tables.",
          ),
        ],
      ),
    ),
    { frame: { left: 0, top: 0, width: SLIDE.width, height: SLIDE.height }, baseUnit: 8 },
  );
}

{
  const slide = presentation.slides.add();
  slide.compose(
    darkRoot(
      grid(
        {
          name: "infra-grid",
          width: fill,
          height: fill,
          columns: [fr(0.92), fr(1.08)],
          rows: [auto, fr(1), auto],
          columnGap: 40,
          rowGap: 28,
          padding: { x: 88, y: 68 },
        },
        [
          titleStack(
            "Efficiency is a headline, not a footnote",
            "The release spends real time on inference engineering, token efficiency, and system design because capability alone is not the whole product story.",
            "#F7FAFC",
            1180,
          ),
          text("OpenAI's efficiency story", {
            name: "infra-kicker",
            width: fill,
            height: hug,
            style: { fontSize: 22, bold: true, color: colors.cyan },
          }),
          panel(
            {
              name: "infra-main",
              width: fill,
              height: fill,
              padding: 28,
              fill: paint(colors.dark2),
            },
            column(
              { name: "infra-main-col", width: fill, height: fill, gap: 14 },
              [
                text("Same latency. Higher capability. Fewer tokens.", {
                  name: "infra-main-title",
                  width: fill,
                  height: hug,
                  style: { fontSize: 44, bold: true, color: "#F7FAFC" },
                }),
                text(
                  "The article says GPT-5.5 matches GPT-5.4 per-token latency in real-world serving while using significantly fewer tokens on the same Codex tasks.",
                  {
                    name: "infra-main-copy",
                    width: fill,
                    height: hug,
                    style: { fontSize: 24, color: "#D5DCE8" },
                  },
                ),
                text("Half the cost of competitive frontier coding models on Artificial Analysis's Coding Index.", {
                  name: "infra-main-copy-2",
                  width: fill,
                  height: hug,
                  style: { fontSize: 21, color: colors.cyan },
                }),
              ],
            ),
          ),
          column(
            { name: "infra-right", width: fill, height: fill, gap: 18 },
            [
              noteCard(
                "Infrastructure co-design",
                "GPT-5.5 was co-designed for, trained with, and served on NVIDIA GB200 and GB300 NVL72 systems.",
                colors.cyan,
                "#F0F7FA",
              ),
              noteCard(
                "Model helps build the system",
                "OpenAI says Codex and GPT-5.5 helped identify and implement stack improvements that increased token generation speed by more than 20%.",
                colors.coral,
                "#FAF1EE",
              ),
              noteCard(
                "Fast mode in Codex",
                "GPT-5.5 is also offered in Fast mode in Codex, generating tokens 1.5x faster for 2.5x the cost.",
                colors.lime,
                "#F3F8EC",
              ),
            ],
          ),
          sourceLine(
            "Sources: release lines 46-47, 190-196, 297-301, and 322-324.",
            "#93A0B5",
          ),
        ],
      ),
    ),
    { frame: { left: 0, top: 0, width: SLIDE.width, height: SLIDE.height }, baseUnit: 8 },
  );
}

{
  const slide = presentation.slides.add();
  slide.compose(
    lightRoot(
      grid(
        {
          name: "safety-grid",
          width: fill,
          height: fill,
          columns: [fr(1), fr(1)],
          rows: [auto, fr(1), auto],
          columnGap: 36,
          rowGap: 28,
          padding: { x: 88, y: 68 },
        },
        [
          titleStack(
            "Safety and cybersecurity are part of the launch story",
            "The article does not frame GPT-5.5 as an unconstrained capability jump. It frames launch access, safeguards, and trusted-use controls together.",
          ),
          text("Exact release posture", {
            name: "safety-kicker",
            width: fill,
            height: hug,
            style: { fontSize: 22, bold: true, color: colors.coral },
          }),
          column(
            { name: "safety-left", width: fill, height: fill, gap: 22 },
            [
              noteCard(
                "Strongest safeguards to date",
                "OpenAI says GPT-5.5 launched with its strongest safeguards so far and went through the full preparedness and governance process before release.",
                colors.cyan,
                colors.panel,
              ),
              noteCard(
                "High, not Critical",
                "Biological/chemical and cybersecurity capabilities are treated as High under the Preparedness Framework. The article explicitly says GPT-5.5 did not reach Critical cyber capability.",
                colors.gold,
                colors.panel,
              ),
            ],
          ),
          column(
            { name: "safety-right", width: fill, height: fill, gap: 22 },
            [
              noteCard(
                "Tighter cyber controls",
                "The release describes stricter classifiers, tighter controls around higher-risk cyber requests, and additional protections for repeated misuse.",
                colors.coral,
                colors.panel,
              ),
              noteCard(
                "Trusted access path",
                "Trusted Access for Cyber is presented as the mechanism for verified defensive users who need fewer restrictions for legitimate security work.",
                colors.lime,
                colors.panel,
              ),
            ],
          ),
          sourceLine(
            "Sources: release lines 302-316 and the April 24, 2026 update linking the revised system card.",
          ),
        ],
      ),
    ),
    { frame: { left: 0, top: 0, width: SLIDE.width, height: SLIDE.height }, baseUnit: 8 },
  );
}

{
  const slide = presentation.slides.add();
  slide.compose(
    lightRoot(
      grid(
        {
          name: "availability-grid",
          width: fill,
          height: fill,
          columns: [fr(1), fr(1)],
          rows: [auto, fr(1), fr(1), auto],
          columnGap: 28,
          rowGap: 22,
          padding: { x: 88, y: 68 },
        },
        [
          titleStack(
            "Availability and pricing",
            "This part changed quickly: the article was published on April 23, 2026, and updated on April 24, 2026 to note API availability.",
          ),
          text("What is available where", {
            name: "availability-kicker",
            width: fill,
            height: hug,
            style: { fontSize: 22, bold: true, color: colors.cyan },
          }),
          noteCard(
            "ChatGPT",
            "GPT-5.5 Thinking: Plus, Pro, Business, Enterprise.\nGPT-5.5 Pro: Pro, Business, Enterprise.",
            colors.cyan,
            colors.cyan2,
          ),
          noteCard(
            "Codex",
            "GPT-5.5: Plus, Pro, Business, Enterprise, Edu, Go.\nContext window: 400K.\nFast mode: 1.5x faster for 2.5x the cost.",
            colors.coral,
            colors.coral2,
          ),
          panel(
            {
              name: "api-panel",
              width: fill,
              height: fill,
              padding: 28,
              fill: paint(colors.panel),
              columnSpan: 2,
            },
            column(
              { name: "api-panel-col", width: fill, height: fill, gap: 14 },
              [
                text("API", {
                  name: "api-title",
                  width: fill,
                  height: hug,
                  style: { fontSize: 26, bold: true, color: colors.ink },
                }),
                text(
                  "Responses API and Chat Completions API. Context window: 1M.\n\ngpt-5.5: $5 per 1M input tokens, $30 per 1M output tokens.\n\ngpt-5.5-pro: $30 per 1M input tokens, $180 per 1M output tokens.\n\nBatch and Flex pricing are available at half the standard rate. Priority processing is 2.5x the standard rate.",
                  {
                    name: "api-copy",
                    width: fill,
                    height: hug,
                    style: { fontSize: 20, color: colors.ink },
                  },
                ),
              ],
            ),
          ),
          sourceLine(
            "Availability and pricing from the OpenAI release, lines 317-324, plus the dated update note on line 40.",
          ),
        ],
      ),
    ),
    { frame: { left: 0, top: 0, width: SLIDE.width, height: SLIDE.height }, baseUnit: 8 },
  );
}

{
  const slide = presentation.slides.add();
  slide.compose(
    darkRoot(
      grid(
        {
          name: "takeaway-grid",
          width: fill,
          height: fill,
          columns: [fr(1.08), fr(0.92)],
          rows: [auto, fr(1), auto],
          columnGap: 40,
          rowGap: 28,
          padding: { x: 88, y: 68 },
        },
        [
          titleStack(
            "What to remember about GPT-5.5",
            "This is not just a benchmark release. OpenAI is trying to sell a workflow shift: more autonomy, better tool use, and production-ready speed.",
            "#F7FAFC",
            1180,
          ),
          text("Bottom line", {
            name: "takeaway-kicker",
            width: fill,
            height: hug,
            style: { fontSize: 22, bold: true, color: colors.cyan },
          }),
          column(
            { name: "takeaway-left", width: fill, height: fill, gap: 20 },
            [
              noteCard(
                "1. The main product story is autonomy",
                "The article repeatedly returns to long-running tasks, tool loops, and the model carrying work through without constant supervision.",
                colors.cyan,
                "#F0F7FA",
              ),
              noteCard(
                "2. The economic story is efficiency",
                "OpenAI pairs capability gains with token efficiency, real-world latency claims, and infrastructure improvements.",
                colors.coral,
                "#FAF1EE",
              ),
              noteCard(
                "3. The launch story is capability plus control",
                "Cyber safeguards, trusted access, and staged availability are treated as part of the product, not as side notes.",
                colors.lime,
                "#F3F8EC",
              ),
            ],
          ),
          panel(
            {
              name: "takeaway-right",
              width: fill,
              height: fill,
              padding: 28,
              fill: paint(colors.dark2),
            },
            column(
              { name: "takeaway-right-col", width: fill, height: fill, gap: 16 },
              [
                text("A crisp intro for your audience", {
                  name: "takeaway-right-title",
                  width: fill,
                  height: hug,
                  style: { fontSize: 28, bold: true, color: "#F7FAFC" },
                }),
                text(
                  "GPT-5.5 is OpenAI's April 2026 release focused on real computer work. The official message is simple: it stays on task longer, uses tools more reliably, reaches better outcomes with fewer tokens, and is being rolled out with stronger safeguards and clearer access tiers.",
                  {
                    name: "takeaway-right-copy",
                    width: fill,
                    height: hug,
                    style: { fontSize: 24, color: "#E7EDF6" },
                  },
                ),
              ],
            ),
          ),
          sourceLine(
            "Deck based on the official OpenAI article Introducing GPT-5.5 and its dated update note.",
            "#93A0B5",
          ),
        ],
      ),
    ),
    { frame: { left: 0, top: 0, width: SLIDE.width, height: SLIDE.height }, baseUnit: 8 },
  );
}

const workspace = fileURLToPath(new URL("..", import.meta.url));
const outputPath = path.join(workspace, "output", "output.pptx");
const previewDir = path.join(workspace, "scratch", "previews");
const layoutDir = path.join(workspace, "scratch", "layouts");

await mkdir(previewDir, { recursive: true });
await mkdir(layoutDir, { recursive: true });

const pptx = await PresentationFile.exportPptx(presentation);
await saveBlob(pptx, outputPath);

for (let i = 0; i < presentation.slides.count; i += 1) {
  const slide = presentation.slides.getItem(i);
  const png = await slide.export({ format: "png" });
  await saveBlob(png, path.join(previewDir, `slide-${String(i + 1).padStart(2, "0")}.png`));
  const layout = await slide.export({ format: "layout" });
  await saveBlob(layout, path.join(layoutDir, `slide-${String(i + 1).padStart(2, "0")}.json`));
}

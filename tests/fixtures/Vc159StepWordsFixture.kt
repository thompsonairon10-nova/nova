package com.nova.agent

import org.json.JSONObject
import java.io.File

/**
 * Vc159StepWordsFixture — host proof for BUILD 67, item 2:
 * STEPS = HER DOING-WORDS ONLY (charter:
 * nova-67-charter/DEFECT-steps-agent-names.md; design: the
 * lane's DESIGN.md item 2).
 *
 *  B1  THE CHARTER LEG: a step built from a named-agent
 *      dispatch (a tool id as its title, a seat name in its
 *      doing) renders a step line with NO agent/tool name —
 *      the header speaks the kind's doing-word.
 *  B2  the construction seam: a Step stored from a raw
 *      tool-id title carries the scrubbed title; its doing
 *      and tell are identity-scrubbed in text form.
 *  B3  the render seams: stepDisplayTitle and the thinking
 *      summary's bullet line drop identity tokens and pass
 *      clean text untouched.
 *  B4  NovaAutoRun's fallbacks: an unmapped action's title
 *      and doing are plain doing forms, never the raw tool
 *      id the old `else -> a.tool` spoke.
 *  B5  source shape: headerPhraseFor's chain no longer
 *      consults the tool-name fallback.
 */
object Vc159StepWordsFixture {
    private var failures = 0
    private var checks = 0

    private fun check(name: String, cond: Boolean, detail: Any? = "") {
        checks++
        if (cond) {
            println("PASS $name")
        } else {
            failures++
            println("FAIL $name $detail")
        }
    }

    private fun stepJson(type: String, icon: String, title: String, doing: String): JSONObject =
        JSONObject()
            .put("kind", "step")
            .put("type", type)
            .put("icon", icon)
            .put("title", title)
            .put("doing", doing)
            .put("state", "running")

    @JvmStatic
    fun main(args: Array<String>) {
        val dir = File(args[0])
        dir.mkdirs()
        File(dir, "nova_store").mkdirs()
        NovaStore.init(dir)
        val tree = File(args[1])
        val srcDir = File(tree, "project/src/com/nova/agent")

        // ---------- B1: the charter leg ----------
        val namedDispatch = stepJson("tool", "shell", "nova_linux", "Asking the Hands agent to run it")
        val header = NovaSteps.headerPhraseFor(listOf(namedDispatch))
        check("B1 a named-agent dispatch renders a step line with no tool id and no agent name",
            !header.contains("nova_linux") && !header.contains("Hands agent") && !header.contains("agent", ignoreCase = true),
            header)
        check("B1 the step line is the kind's doing-word",
            header == NovaSteps.doingWordFor("tool", "shell"), header)
        val cleanStep = stepJson("tool", "video", "Post the clip", "Posting your clip")
        check("B1 a clean doing-word step line passes untouched",
            NovaSteps.headerPhraseFor(listOf(cleanStep)) == "Posting your clip")

        // ---------- B2: the construction seam ----------
        val built = NovaSteps.Step(
            id = "s1", type = "tool", icon = "shell",
            title = "nova_linux",
            tell = "I am asking the Hands agent to check the build",
            doing = "Running nova_linux on your phone"
        )
        check("B2 a Step stored from a raw tool-id title carries no tool id",
            !built.title.contains("nova_linux"), built.title)
        check("B2 the stored doing is identity-scrubbed",
            !built.doing.contains("nova_linux"), built.doing)
        check("B2 the stored tell is identity-scrubbed",
            !built.tell.contains("Hands agent"), built.tell)

        // ---------- B3: the render seams ----------
        check("B3 stepDisplayTitle drops a tool-id title to the neutral word",
            NovaStepsView.stepDisplayTitle("nova_linux") == "Working")
        check("B3 stepDisplayTitle passes a clean title untouched",
            NovaStepsView.stepDisplayTitle("Posting your clip") == "Posting your clip")
        val bullet = NovaStepsView.thinkingBulletLine("I will ask the Hands agent to run nova_linux now and check the result")
        check("B3 a thinking bullet renders no agent name and no tool id",
            !bullet.contains("Hands agent") && !bullet.contains("nova_linux"), bullet)
        check("B3 a clean thinking bullet passes untouched",
            NovaStepsView.thinkingBulletLine("I am checking the page he sent me") == "I am checking the page he sent me")

        // ---------- B4: NovaAutoRun's fallbacks ----------
        val unknown = NovaAutoRun.Action(tool = "some_new_tool")
        check("B4 an unmapped action's step title is a doing form, never the raw tool id",
            NovaAutoRun.stepTitleFor(unknown) == "Work on your phone", NovaAutoRun.stepTitleFor(unknown))
        check("B4 an unmapped action's doing is a doing form, never the raw tool id",
            NovaAutoRun.doingFor(unknown) == "Working on your phone", NovaAutoRun.doingFor(unknown))
        check("B4 a mapped action keeps its doing-word",
            NovaAutoRun.doingFor(NovaAutoRun.Action(tool = "tap")) == "Tapping on your phone")

        // ---------- B5: source shape ----------
        val steps = File(srcDir, "NovaSteps.kt").readText()
        val headerRegion = steps.substringAfter("fun headerPhraseFor(steps: List<JSONObject>)")
            .substringBefore("fun headerPhraseForEpisodes")
        check("B5 headerPhraseFor never consults the tool-name fallback",
            !headerRegion.contains("toolNameFor("), headerRegion.take(400))

        println("VC159 STEPWORDS SUMMARY: $checks checks, $failures failures")
        if (failures > 0) kotlin.system.exitProcess(1)
    }
}

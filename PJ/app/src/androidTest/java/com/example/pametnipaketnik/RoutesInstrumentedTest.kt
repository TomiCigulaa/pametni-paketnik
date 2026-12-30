package com.example.pametnipaketnik

import androidx.lifecycle.ViewModelProvider
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.pametnipaketnik.ui.routes.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoutesInstrumentedTest {
    private fun waitFor(condition: () -> Boolean) {
        val until = System.currentTimeMillis() + 120000
        while (System.currentTimeMillis() < until) {
            if (condition()) return
            Thread.sleep(100)
        }
        throw AssertionError("Timeout")
    }

    @Test
    fun selectionOptimizationRotationAndCancellation() {
        ActivityScenario.launch(RoutesPreviewActivity::class.java).use { scenario ->
            lateinit var model: RoutesViewModel
            scenario.onActivity {
                model =
                    ViewModelProvider(it.supportFragmentManager.fragments.first())[
                        RoutesViewModel::class.java]
            }
            waitFor { model.data != null }
            assertEquals(126, model.data!!.stops.size)
            scenario.onActivity {
                assertEquals(126, model.selected.size)
                model.selected.clear()
                model.run()
                assertTrue(model.state.value!!.message.contains("vsaj dve"))
                model.selected.add(0)
                model.run()
                assertFalse(model.state.value!!.running)
                model.selected.add(1)
                model.budget = "100"
                model.run()
            }
            waitFor {
                check(!model.state.value!!.message.startsWith("Izračun ni uspel")) {
                    model.state.value!!.message
                }
                model.state.value?.completed == true
            }
            assertEquals(2, model.state.value!!.path.size)
            assertTrue(model.state.value!!.points.size > 2)
            scenario.recreate()
            scenario.onActivity {
                val restored =
                    ViewModelProvider(it.supportFragmentManager.fragments.first())[
                        RoutesViewModel::class.java]
                assertSame(model, restored)
                assertTrue(restored.state.value!!.completed)
            }
            for (time in listOf(false, true)) {
                scenario.onActivity {
                    model.selected.addAll(0 until 126)
                    model.time = time
                    model.budget = "126000"
                    model.run()
                }
                waitFor {
                    check(!model.state.value!!.message.startsWith("Izračun ni uspel")) {
                        model.state.value!!.message
                    }
                    model.state.value?.completed == true && model.state.value!!.path.size == 126
                }
                val state = model.state.value!!
                assertEquals(126, state.path.toSet().size)
                assertTrue(state.metres > 0 && state.seconds > 0 && state.points.size > 126)
                InstrumentationRegistry.getInstrumentation().waitForIdleSync()
                Thread.sleep(1500) // Allow the map renderer to finish the evidence frame.
                val screenshot =
                    InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot()
                val context = InstrumentationRegistry.getInstrumentation().targetContext
                context
                    .openFileOutput(if (time) "route-time.png" else "route-distance.png", 0)
                    .use {
                        screenshot.compress(android.graphics.Bitmap.CompressFormat.PNG, 100, it)
                    }
            }
            scenario.onActivity {
                model.budget = "10000000"
                model.run()
                model.cancel()
            }
            waitFor { model.state.value?.running == false }
            assertTrue(model.state.value!!.message.contains("preklicano"))
        }
    }
}

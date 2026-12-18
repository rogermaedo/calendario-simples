package br.com.maedodeam.calendariosimples.benchmark

import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Tempo de abertura (timeToInitialDisplay / timeToFullDisplay) em build release. */
@RunWith(AndroidJUnit4::class)
class StartupBenchmark {
    @get:Rule
    val rule = MacrobenchmarkRule()

    @Test fun coldNoProfile() = startup(StartupMode.COLD, CompilationMode.None())
    @Test fun coldBaselineProfile() = startup(StartupMode.COLD, CompilationMode.Partial(BaselineProfileMode.Require))
    @Test fun warmBaselineProfile() = startup(StartupMode.WARM, CompilationMode.Partial(BaselineProfileMode.Require))
    @Test fun hotBaselineProfile() = startup(StartupMode.HOT, CompilationMode.Partial(BaselineProfileMode.Require))

    private fun startup(mode: StartupMode, compilation: CompilationMode) = rule.measureRepeated(
        packageName = PACKAGE,
        metrics = listOf(StartupTimingMetric()),
        iterations = 15,
        startupMode = mode,
        compilationMode = compilation,
        setupBlock = { pressHome() },
    ) {
        startActivityAndWait()
        waitForCalendar()
    }
}

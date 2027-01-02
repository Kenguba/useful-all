package asia.jpedu.mail.patterns.back

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PagePredictiveBackStateTest {
    @Test fun transformsAndFallbackCommit() {
        assertEquals(0f, HorizontalPageTransform.dx(0f, 1080f), 1e-4f)
        assertEquals(540f, HorizontalPageTransform.dx(0.5f, 1080f), 1e-4f)
        assertEquals(1080f, HorizontalPageTransform.dx(1f, 1080f), 1e-4f)
        assertEquals(1200f, VerticalPageTransform.dy(0.5f, 2400f), 1e-4f)
        val st = PagePredictiveBackState()
        var hit = 0
        st.triggerCommit { hit += 1 }
        st.onTriggerCommit = { hit += 10 }
        st.triggerCommit { hit += 100 }
        assertEquals(11, hit)
        assertTrue(PredictiveBackSpec.PEEK_REMAIN_PX > 0f)
    }

    @Test fun commitLocksEdgeUntilReset() {
        val st = PagePredictiveBackState()
        assertEquals(0f, st.progressState.floatValue, 1e-4f)
        var seen = -1f
        st.onTriggerCommit = { st.progressState.floatValue = 1f; seen = st.progressState.floatValue }
        st.triggerCommit { seen = -2f }
        assertEquals(1f, seen, 1e-4f)
        assertEquals(1f, st.progressState.floatValue, 1e-4f)
        assertEquals(1080f, HorizontalPageTransform.dx(st.progressState.floatValue, 1080f), 1e-4f)
        assertEquals(2400f, VerticalPageTransform.dy(st.progressState.floatValue, 2400f), 1e-4f)
        st.progressState.floatValue = 0f
        assertEquals(0f, st.progressState.floatValue, 1e-4f)
    }

    @Test fun syncLayerKeyResetsLockedEdge() {
        val st = PagePredictiveBackState()
        st.syncLayerKey("overlay:1:DETAIL")
        st.progressState.floatValue = 1f
        st.syncLayerKey("overlay:1:DETAIL")
        assertEquals(1f, st.progressState.floatValue, 1e-4f)
        st.syncLayerKey("folder:1:MAIN")
        assertEquals(0f, st.progressState.floatValue, 1e-4f)
        assertEquals(0f, HorizontalPageTransform.dx(st.progressState.floatValue, 1080f), 1e-4f)
        st.progressState.floatValue = 1f
        st.syncLayerKey(null)
        assertEquals(0f, st.progressState.floatValue, 1e-4f)
    }
}

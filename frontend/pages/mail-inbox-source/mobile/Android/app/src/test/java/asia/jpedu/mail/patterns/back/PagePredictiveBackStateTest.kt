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
}

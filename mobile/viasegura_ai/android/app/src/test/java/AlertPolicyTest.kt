package pe.edu.unsaac.viasegura_ai

import org.junit.Assert.*
import org.junit.Test

class AlertPolicyTest {
    private val events=mutableListOf<String>()
    private val p=AlertPolicy { events.add(it) }.apply { sound(true) }
    private fun box(id:Int?=14,x:Double=0.0)=Hit(listOf(x,0.0,x+10,10.0),id)
    private fun confirm(vararg hits:Hit) {
        for(t in listOf(0L,300L,600L)) p.update(t,hits.toList())
    }

    @Test fun catalog() {
        assertEquals(43,messages.size)
        assertTrue(messages.all { it.startsWith("Posible") })
    }
    @Test fun accepted() {
        confirm(box())
        assertEquals("Posible señal de alto.",p.next(600)?.text)
    }
    @Test fun silence() {
        confirm()
        assertNull(p.next(600))
    }
    @Test fun temporal() {
        for(t in listOf(0L,100L,200L)) p.update(t,listOf(box()))
        assertNull(p.next(200))
        p.update(450,listOf(box()))
        assertNotNull(p.next(450))
    }
    @Test fun unknown() {
        confirm(box(null),box(null,40.0))
        assertNull(p.next(600))
        p.update(1200,listOf(box(null),box(null,40.0)))
        assertEquals("Posible señal de tránsito no identificada.",p.next(1200)?.text)
        p.finish(true)
        assertNull(p.next(1300))
    }
    @Test fun priorityAndSerial() {
        confirm(box(0),box(27,21.0))
        assertEquals(27,p.next(600)?.category)
        assertNull(p.next(610))
        p.finish(true)
        assertEquals(0,p.next(700)?.category)
    }
    @Test fun differentObjects() {
        confirm(box(),box(14,30.0))
        val first=p.next(600)!!
        p.finish(true)
        assertNotEquals(first.track,p.next(650)!!.track)
    }
    @Test fun repeat() {
        confirm(box())
        p.next(600)
        p.finish(true)
        for(i in 1..19) {
            p.update(600L+i*1000,listOf(box(14,1.0)))
            assertNull(p.next(600L+i*1000))
        }
        p.update(20600,listOf(box()))
        assertNotNull(p.next(20600))
    }
    @Test fun stale() {
        confirm(box())
        assertNull(p.next(2100))
        assertTrue(events.any { "perdida" in it })
    }
    @Test fun expiry() {
        confirm(box())
        for(i in 1..4) p.update(600L+i*1000,listOf(box()))
        assertNull(p.next(4600))
        assertTrue(events.any { "caducada" in it })
    }
    @Test fun loss() {
        confirm(box())
        p.update(610,emptyList())
        assertNull(p.next(620))
    }
    @Test fun changed() {
        confirm(box())
        p.update(650,listOf(box(null)))
        assertNull(p.next(650))
    }
    @Test fun muted() {
        p.sound(false)
        confirm(box())
        assertNull(p.next(600))
        p.sound(true)
        assertNull(p.next(601))
    }
    @Test fun noVoice() {
        p.sound(true,false)
        confirm(box())
        assertFalse(p.enabled)
        assertNull(p.next(600))
    }
    @Test fun stop() {
        confirm(box(),box(0,25.0))
        p.next(600)
        p.reset("detener")
        assertNull(p.current)
        assertNull(p.next(610))
    }
    @Test fun synthesisError() {
        confirm(box(),box(0,25.0))
        p.next(600)
        p.finish(false)
        assertFalse(p.enabled)
        assertNull(p.next(610))
    }
    @Test fun sameClassAfterFlicker() {
        confirm(box())
        p.next(600)
        p.finish(true)
        p.update(700,listOf(box(null)))
        for(i in 1..3) p.update(700L+300*i,listOf(box()))
        assertNull(p.next(1600))
    }

    @Test fun queueEvidence() {
        val hits=listOf(box(),box(26,20.0),box(0,40.0),box(38,60.0))
        confirm(*hits.toTypedArray())
        assertEquals(26,p.next(600)?.category)
        for(i in 1..4) p.update(600L+1000*i,hits.take(3))
        p.finish(true)
        assertNull(p.next(4600))
        events.forEach { println("SYNTHETIC $it") }
    }

    @Test fun customPriority() {
        val priorities=AlertConfig().priorities+("mandatory" to 9)
        val policy=AlertPolicy(AlertConfig(priorities=priorities))
        policy.sound(true)
        for(i in 0..2) policy.update(i*300L,listOf(box(27),box(38,60.0)))
        assertEquals(38,policy.next(600)?.category)
    }
}

package io.github.yylsping.coolapkpurifier;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public final class NavigationObserverGuardTest {
    static final class Registry { Object observers = new ArrayList<>(); }
    static final class Adapter { Registry observable = new Registry(); }
    static final class Binder { Adapter adapter = new Adapter(); Object observer = new Object(); }
    static Field field(Class<?> type, String name) throws Exception {
        Field f = type.getDeclaredField(name); f.setAccessible(true); return f;
    }
    static boolean repair(Binder b) throws Exception {
        return NavigationObserverGuard.repairPair(b, field(Binder.class, "adapter"), field(Binder.class, "observer"),
                field(Adapter.class, "observable"), field(Registry.class, "observers"));
    }
    @SuppressWarnings("unchecked") static List<Object> observers(Binder b) {
        return (List<Object>) b.adapter.observable.observers;
    }
    @Test public void registeredPairAndOtherObserversRemainUntouched() throws Exception {
        Binder b = new Binder(); Adapter original = b.adapter; Object observer = b.observer, other = new Object();
        List<Object> list = observers(b); list.add(other); list.add(observer);
        assertFalse(repair(b));
        assertSame(original, b.adapter); assertSame(observer, b.observer);
        assertEquals(List.of(other, observer), list);
    }
    @Test public void stalePairClearsOnlyBinderReferencesAndIsIdempotent() throws Exception {
        Binder b = new Binder(); Object other = new Object(); List<Object> list = observers(b); list.add(other);
        assertTrue(repair(b)); assertNull(b.adapter); assertNull(b.observer);
        assertEquals(List.of(other), list); assertFalse(repair(b));
    }
    @Test public void absentObserverDoesNotDiscardAdapter() throws Exception {
        Binder b = new Binder(); Adapter original = b.adapter; b.observer = null;
        assertFalse(repair(b)); assertSame(original, b.adapter);
    }
    @Test public void unreadableRegistryFailsBeforeChangingEitherReference() throws Exception {
        Binder b = new Binder(); Adapter original = b.adapter; Object observer = b.observer;
        b.adapter.observable.observers = new Object();
        try { repair(b); fail("invalid registry must not be treated as empty"); }
        catch (IllegalStateException expected) { }
        assertSame(original, b.adapter); assertSame(observer, b.observer);
    }
}

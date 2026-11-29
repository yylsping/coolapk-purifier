package io.github.yylsping.coolapkpurifier;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.List;
import org.json.JSONObject;

/** Repairs a stale host binder pair before its normal unbind/rebind sequence. */
final class NavigationObserverGuard {
    static final class Spec {
        final String ownerClass, bindMethod, fragmentInterface, adapterField, observerField;
        Spec(JSONObject json) throws TargetManifest.ManifestException {
            ownerClass = required(json, "ownerClass");
            bindMethod = required(json, "bindMethod");
            fragmentInterface = required(json, "fragmentInterface");
            adapterField = required(json, "adapterField");
            observerField = required(json, "observerField");
        }
        private static String required(JSONObject json, String key) throws TargetManifest.ManifestException {
            return SpecJson.required(json, key, "bottomNavigation.observerGuard");
        }
    }

    final Method bind;
    final Field adapter, observer, observable, observers;

    private NavigationObserverGuard(Method bind, Field adapter, Field observer,
                                    Field observable, Field observers) {
        this.bind = bind;
        this.adapter = adapter;
        this.observer = observer;
        this.observable = observable;
        this.observers = observers;
    }

    static NavigationObserverGuard verify(Spec spec, ClassLoader loader) throws ReflectiveOperationException {
        Class<?> owner = Class.forName(spec.ownerClass, false, loader);
        Class<?> fragment = Class.forName(spec.fragmentInterface, false, loader);
        Class<?> pager = Class.forName("androidx.viewpager.widget.PagerAdapter", false, loader);
        Method bind = owner.getDeclaredMethod(spec.bindMethod, fragment);
        if (!fragment.isInterface() || bind.getReturnType() != void.class
                || Modifier.isStatic(bind.getModifiers()) || Modifier.isAbstract(bind.getModifiers())
                || Modifier.isNative(bind.getModifiers())) throw new NoSuchMethodException("observer binder shape");
        Field adapter = pairField(owner, spec.adapterField, pager);
        Field observer = pairField(owner, spec.observerField, android.database.DataSetObserver.class);
        Field observable = pager.getDeclaredField("mObservable");
        if (observable.getType() != android.database.DataSetObservable.class
                || Modifier.isStatic(observable.getModifiers())) throw new NoSuchFieldException("pager observable");
        Field observers = android.database.Observable.class.getDeclaredField("mObservers");
        if (!List.class.isAssignableFrom(observers.getType()) || Modifier.isStatic(observers.getModifiers())) {
            throw new NoSuchFieldException("observer registry");
        }
        observable.setAccessible(true);
        observers.setAccessible(true);
        return new NavigationObserverGuard(bind, adapter, observer, observable, observers);
    }

    private static Field pairField(Class<?> owner, String name, Class<?> type) throws ReflectiveOperationException {
        Field field = owner.getDeclaredField(name);
        if (field.getType() != type || Modifier.isStatic(field.getModifiers()) || Modifier.isFinal(field.getModifiers())) {
            throw new NoSuchFieldException("observer pair shape");
        }
        field.setAccessible(true);
        return field;
    }

    boolean repair(Object binder) throws ReflectiveOperationException {
        return repairPair(binder, adapter, observer, observable, observers);
    }

    // The registry is authoritative. Never unregister or remove any observer here.
    static boolean repairPair(Object binder, Field adapterField, Field observerField,
                              Field observableField, Field observersField) throws ReflectiveOperationException {
        Object adapter = adapterField.get(binder);
        Object observer = observerField.get(binder);
        if (adapter == null || observer == null) return false;
        Object observable = observableField.get(adapter);
        Object registry = observersField.get(observable);
        if (!(registry instanceof List<?>)) throw new IllegalStateException("observer registry unavailable");
        synchronized (registry) {
            if (((List<?>) registry).contains(observer)) return false;
            adapterField.set(binder, null);
            try {
                observerField.set(binder, null);
            } catch (IllegalAccessException | RuntimeException failure) {
                adapterField.set(binder, adapter);
                throw failure;
            }
            return true;
        }
    }
}

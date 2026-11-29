package io.github.yylsping.coolapkpurifier;

import org.json.JSONObject;
import org.junit.Test;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import static org.junit.Assert.*;

/** Contracts checked against the 16.7.4 business DEX, never a neighboring profile. */
public final class TargetManifest1674ProfileTest {
    private static TargetProfile profile() {
        TargetProfile p = TestManifests.manifest().validatedProfileFor(2611261L);
        assertNotNull(p);
        return p;
    }

    @Test public void exactVersionHasEveryTargetAndRejectsNeighbors() throws Exception {
        TargetManifest manifest = TestManifests.manifest();
        assertEquals("16.7.4", profile().versionName);
        assertNull(manifest.validatedProfileFor(2611260L));
        assertNull(manifest.validatedProfileFor(2611262L));
        JSONObject root = new JSONObject(new String(TestManifests.rawBytes(), StandardCharsets.UTF_8));
        JSONObject targets = null;
        for (int i = 0; i < root.getJSONArray("profiles").length(); i++) {
            JSONObject p = root.getJSONArray("profiles").getJSONObject(i);
            if (p.getLong("versionCode") == 2611261L) targets = p.getJSONObject("targets");
        }
        assertNotNull(targets);
        assertEquals(16, targets.length());
        assertNotNull(profile().detailSponsorUi);
        assertNotNull(profile().autoCommentPrompt);
        assertNotNull(profile().relatedIconListUi);
        assertNotNull(profile().relatedContentUi);
    }

    @Test public void changedHoldersAndTerminalsPinNewDataContracts() {
        TargetProfile p = profile();
        assertEquals("Lt55;->\u0785(Ljava/lang/Object;)V", p.replySponsor.descriptor());
        assertEquals("y57", p.sameTopic.eventClass);
        assertEquals("zj4", p.topicDeviceRecommend.ownerClass);
        assertEquals("zj4", p.topicDeviceRecommend.parameterTypes.get(1));
        assertEquals("g05", p.topicDeviceRecommendUi.ownerClass);
        assertEquals("bw", p.searchHotCapsuleUi.ownerClass);
        assertEquals("t5f", p.searchHotWordsUi.ownerClass);
        assertEquals("s5f", p.searchHotRankingsUi.ownerClass);
        assertEquals(Arrays.asList("android.view.View", "androidx.databinding.DataBindingComponent", "ga7", "m24"),
                p.searchHotRankingsUi.constructorParams);
    }

    @Test public void genericGlassKeepsRendererAndCaptureTypesConsistent() {
        BottomNavigationTargetSpec n = profile().bottomNavigation;
        assertTrue(n.genericGlass);
        assertFalse(n.legacy());
        assertEquals("at1", n.glassRendererOwner);
        assertEquals(n.glassRendererOwner, n.slotsOwner);
        assertEquals("bx8", n.configClass);
        assertEquals(n.configClass, n.rendererParams.get(1));
        assertEquals("uk", n.itemClass);
        assertEquals("mx8", n.postSlotClass);
        assertEquals(n.postSlotClass, n.rendererParams.get(5));
        assertEquals(18, n.glassRendererParams.size());
        assertEquals(n.rendererParams.get(6), n.glassRendererParams.get(6));
        assertEquals(n.rendererParams.get(7), n.glassRendererParams.get(7));
        assertEquals(n.rendererParams.get(8), n.glassRendererParams.get(10));
        assertEquals(15, n.slotsParams.size());
        assertEquals("f29", n.slotsParams.get(9));
        assertEquals("vt1", TestManifests.manifest().validatedProfileFor(2611121L).bottomNavigation.glassRendererOwner);
        assertNotNull(n.observerGuard);
        assertEquals("nw5", n.observerGuard.ownerClass);
        assertEquals("\u0780", n.observerGuard.bindMethod);
        assertNull(TestManifests.manifest().validatedProfileFor(2611121L).bottomNavigation.observerGuard);
    }

    @Test public void incompleteObserverGuardRejectsManifest() throws Exception {
        JSONObject root = new JSONObject(new String(TestManifests.rawBytes(), StandardCharsets.UTF_8));
        for (int i = 0; i < root.getJSONArray("profiles").length(); i++) {
            JSONObject p = root.getJSONArray("profiles").getJSONObject(i);
            if (p.getLong("versionCode") == 2611261L) {
                p.getJSONObject("targets").getJSONObject("bottomNavigation")
                        .getJSONObject("observerGuard").remove("observerField");
            }
        }
        try {
            TargetManifest.parse(root.toString().getBytes(StandardCharsets.UTF_8));
            fail("partial observer repair contract must fail closed");
        } catch (TargetManifest.ManifestException expected) { }
    }
}

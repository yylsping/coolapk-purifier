package io.github.yylsping.coolapkpurifier;

import com.coolapk.market.model.Entity;
import java.lang.reflect.Method;
import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

/** 16.7.5 business DEX contracts, including targets outside the offline generator. */
public final class TargetManifest1675ProfileTest {
    private static TargetProfile profile() {
        TargetProfile profile = TestManifests.manifest().validatedProfileFor(2612081L);
        assertNotNull(profile);
        return profile;
    }

    @Test public void exactVersionOnlyWithAllOptionalTargets() {
        TargetManifest manifest = TestManifests.manifest();
        TargetProfile p = profile();
        assertEquals("16.7.5", p.versionName);
        assertNull(manifest.validatedProfileFor(2612080L));
        assertNull(manifest.validatedProfileFor(2612082L));
        assertNotNull(p.detailSponsorUi);
        assertNotNull(p.topicDeviceRecommendUi);
        assertNotNull(p.autoCommentPrompt);
        assertNotNull(p.relatedIconListUi);
        assertNotNull(p.relatedContentUi);
        assertNotNull(p.searchHotCapsuleUi);
        assertNotNull(p.searchHotWordsUi);
        assertNotNull(p.searchHotRankingsUi);
        assertNotNull(p.bottomNavigation);
        assertNotNull(p.hostUpgrade);
    }

    @Test public void detailAndRecommendationBindersPinNewFieldsAndMethods() {
        TargetProfile p = profile();
        assertEquals("Lcom/coolapk/market/view/ad/\u05ef;->\u0785(Ljava/lang/Object;)V",
                p.detailSponsorUi.descriptor());
        assertEquals("\u0786", p.detailSponsorUi.layoutField);
        assertEquals("Lgi5;->\u0785(Ljava/lang/Object;)V", p.replySponsor.descriptor());
        assertEquals("\u0788", p.replySponsor.layoutField);
        assertEquals("\u052e", p.relatedIconListUi.callbackField);
        assertEquals("\u0792", p.relatedContentUi.methodName);
        assertEquals("ln7", p.sameTopic.eventClass);
        assertEquals("\u0e88", p.sameTopic.semanticMethod);
        assertEquals("gw4", p.topicDeviceRecommend.ownerClass);
        assertEquals("gw4", p.topicDeviceRecommend.parameterTypes.get(1));
        assertEquals("\u078d", p.topicDeviceRecommend.methodName);
        assertEquals("qc5", p.topicDeviceRecommendUi.ownerClass);
        assertEquals("\u052a", p.autoCommentPrompt.methodName);
    }

    @Test public void detailAndReplyTemplatesDoNotOverlapOrHideOrdinaryCards() throws Exception {
        TargetProfile p = profile();
        Method getter = Entity.class.getMethod("getEntityTemplate");
        for (String template : new String[]{"sponsorForFeedDetail", "feedDetailReplySponsorCard",
                "iconListCard", "SponsorForFeedDetail", null}) {
            Entity card = new Entity(template);
            assertEquals("sponsorForFeedDetail".equals(template),
                    D1DetailSponsorDelta.isExactDetailSponsorEntity(
                            p.detailSponsorUi, card, Entity.class, getter));
            assertEquals("feedDetailReplySponsorCard".equals(template),
                    D2ReplySponsorReplacement.isExactReplySponsorEntity(
                            p.replySponsor, card, Entity.class, getter));
        }
    }

    @Test public void searchHoldersHaveDistinctCardConstructors() {
        TargetProfile p = profile();
        assertEquals("q00", p.searchHotCapsuleUi.ownerClass);
        assertEquals("tyf", p.searchHotWordsUi.ownerClass);
        assertEquals("syf", p.searchHotRankingsUi.ownerClass);
        assertEquals(Arrays.asList("android.view.View", "androidx.databinding.DataBindingComponent", "rr7"),
                p.searchHotWordsUi.constructorParams);
        assertEquals(Arrays.asList("android.view.View", "androidx.databinding.DataBindingComponent", "rr7", "je4"),
                p.searchHotRankingsUi.constructorParams);
    }

    @Test public void navigationUsesMatchingGlassTypesAndNewAvatarAndPagerBinder() {
        BottomNavigationTargetSpec n = profile().bottomNavigation;
        assertTrue(n.genericGlass);
        assertEquals("re9", n.configClass);
        assertEquals(n.configClass, n.rendererParams.get(1));
        assertEquals("en", n.itemClass);
        assertEquals("cf9", n.postSlotClass);
        assertEquals(n.postSlotClass, n.rendererParams.get(5));
        assertEquals("w12", n.glassRendererOwner);
        assertEquals(n.glassRendererOwner, n.slotsOwner);
        assertEquals(18, n.glassRendererParams.size());
        assertEquals(Arrays.asList("sj9", "nj9", "rj9"), n.rendererParams.subList(6, 9));
        assertEquals(n.rendererParams.subList(6, 8), n.glassRendererParams.subList(6, 8));
        assertEquals("rj9", n.glassRendererParams.get(10));
        assertEquals("vj9", n.slotsParams.get(9));
        assertEquals("\u0791", n.avatarContainerField);
        assertNotNull(n.observerGuard);
        assertEquals("pc6", n.observerGuard.ownerClass);
        assertEquals("bkk", n.observerGuard.fragmentInterface);
        assertEquals("\u0780", n.observerGuard.bindMethod);
        assertEquals("\u052f", n.observerGuard.adapterField);
        assertEquals("\u0560", n.observerGuard.observerField);
    }
}

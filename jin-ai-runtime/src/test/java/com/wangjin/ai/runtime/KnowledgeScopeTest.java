package com.wangjin.ai.runtime;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static com.wangjin.ai.runtime.KnowledgeScopeLab.*;
import static org.assertj.core.api.Assertions.assertThat;

class KnowledgeScopeTest {

    private static final ClientTenant SALON = new ClientTenant("salon", 1);
    private static final ClientTenant ERP = new ClientTenant("erp", 1);
    private static final ClientTenant TRAINING = new ClientTenant("training", 9);

    private static final String SALON_APP = "salon-policy";
    private static final String ERP_APP = "erp-guide";
    private static final String TRAINING_APP = "onboarding";
    private static final String STAFF = "STORE_STAFF";
    private static final String MANAGER = "STORE_MANAGER";

    private static final Identity SALON_STAFF = new Identity(SALON, 7, Set.of(STAFF), Set.of(11L));
    private static final Store SALON_STORE = new Store(SALON, 11);
    private static final Role SALON_ROLE = new Role(SALON, STAFF);

    private static final List<TenantMapping> MAPPINGS = List.of(
            new TenantMapping(SALON, 101, true),
            new TenantMapping(ERP, 202, true),
            new TenantMapping(TRAINING, 101, true)
    );
    private static final Map<String, Application> APPLICATIONS = Map.of(
            SALON_APP, new Application(101, true),
            ERP_APP, new Application(202, true),
            TRAINING_APP, new Application(101, true),
            "closed-policy", new Application(101, false)
    );
    private static final List<AppGrant> GRANTS = List.of(
            grant(SALON, 101, SALON_APP),
            grant(ERP, 202, ERP_APP),
            grant(TRAINING, 101, TRAINING_APP),
            grant(SALON, 101, "closed-policy")
    );
    private static final List<Chunk> CANDIDATES = List.of(
            salonChunk("C1", TRAINING_APP, 101, 11, STAFF, false, 0.99),
            salonChunk("C2", SALON_APP, 202, 11, STAFF, false, 0.98),
            salonChunk("C3", SALON_APP, 101, 12, STAFF, false, 0.97),
            salonChunk("C4", SALON_APP, 101, 11, MANAGER, false, 0.96),
            salonChunk("C5", SALON_APP, 101, 11, STAFF, true, 0.95),
            salonChunk("C6", SALON_APP, 101, 11, STAFF, false, 0.80)
    );

    @Test
    void filtersSixCandidatesBeforeTopKAndPassesOnlyC6ToChat() {
        InMemoryStages stages = new InMemoryStages(CANDIDATES);

        Result result = lab().run(SALON_STAFF, SALON_APP, 1, stages);

        assertThat(result).isEqualTo(new Result(Decision.EVIDENCE_FOUND, 101L, 6, 1, List.of("C6")));
        assertThat(stages.calls()).isEqualTo(new Calls(1, 1, 1));
        assertThat(stages.chatEvidence()).containsExactly("C6");
        printResult("six candidates", result, stages);
    }

    @Test
    void doesNotFillTopKWithRestrictedCandidatesWhenC6IsRemoved() {
        InMemoryStages stages = new InMemoryStages(CANDIDATES.subList(0, 5));

        Result result = lab().run(SALON_STAFF, SALON_APP, 1, stages);

        assertThat(result).isEqualTo(new Result(Decision.NO_EVIDENCE, 101L, 5, 0, List.of()));
        assertThat(stages.calls()).isEqualTo(new Calls(1, 1, 0));
        assertThat(stages.chatEvidence()).isEmpty();
        printResult("without C6", result, stages);
    }

    @Test
    void ranksVisibleCandidatesBeforeLimitingResults() {
        InMemoryStages stages = new InMemoryStages(List.of(
                CANDIDATES.get(5),
                salonChunk("higher", SALON_APP, 101, 11, STAFF, false, 0.90)
        ));

        Result result = lab().run(SALON_STAFF, SALON_APP, 1, stages);

        assertThat(result).isEqualTo(new Result(Decision.EVIDENCE_FOUND, 101L, 2, 2, List.of("higher")));
        assertThat(stages.chatEvidence()).containsExactly("higher");
    }

    @Test
    void mapsTheSameExternalTenantNumberByClientAndIsolatesTheirEvidence() {
        Chunk erpChunk = new Chunk("ERP", 202, ERP_APP, "policy", 3, false,
                Visibility.STORE, new Store(ERP, 11), new Role(ERP, STAFF), 0.94);
        List<Chunk> chunks = List.of(erpChunk, CANDIDATES.get(5));
        Identity erpStaff = new Identity(ERP, 7, Set.of(STAFF), Set.of(11L));
        InMemoryStages salonStages = new InMemoryStages(chunks);
        InMemoryStages erpStages = new InMemoryStages(chunks);

        Result salonResult = lab().run(SALON_STAFF, SALON_APP, 2, salonStages);
        Result erpResult = lab().run(erpStaff, ERP_APP, 2, erpStages);

        assertThat(salonResult).isEqualTo(new Result(Decision.EVIDENCE_FOUND, 101L, 2, 1, List.of("C6")));
        assertThat(erpResult).isEqualTo(new Result(Decision.EVIDENCE_FOUND, 202L, 2, 1, List.of("ERP")));
        assertDenied(lab(), erpStaff, SALON_APP);
        printResult("salon/1", salonResult, salonStages);
        printResult("erp/1", erpResult, erpStages);
    }

    @Test
    void grantsDifferentApplicationsToClientsMappedToTheSameTenant() {
        Identity trainingStaff = new Identity(TRAINING, 7, Set.of(STAFF), Set.of(11L));
        Chunk trainingChunk = new Chunk("TRAINING", 101, TRAINING_APP, "policy", 3, false,
                Visibility.STORE, new Store(TRAINING, 11), new Role(TRAINING, STAFF), 0.90);
        InMemoryStages stages = new InMemoryStages(List.of(CANDIDATES.get(5), trainingChunk));

        Result result = lab().run(trainingStaff, TRAINING_APP, 2, stages);

        assertThat(result).isEqualTo(new Result(Decision.EVIDENCE_FOUND, 101L, 2, 1, List.of("TRAINING")));
        assertDenied(lab(), trainingStaff, SALON_APP);
        assertDenied(lab(), SALON_STAFF, TRAINING_APP);
    }

    @Test
    void checksKnowledgeVersionAndSourceOfStoreAndRoleIndependently() {
        InMemoryStages stages = new InMemoryStages(List.of(
                new Chunk("other-library", 101, SALON_APP, "internal", 3, false, Visibility.STORE,
                        SALON_STORE, SALON_ROLE, 0.99),
                new Chunk("old-version", 101, SALON_APP, "policy", 2, false, Visibility.STORE,
                        SALON_STORE, SALON_ROLE, 0.98),
                new Chunk("other-store-source", 101, SALON_APP, "policy", 3, false, Visibility.STORE,
                        new Store(TRAINING, 11), SALON_ROLE, 0.97),
                new Chunk("other-role-source", 101, SALON_APP, "policy", 3, false, Visibility.STORE,
                        SALON_STORE, new Role(TRAINING, STAFF), 0.96),
                CANDIDATES.get(5)
        ));

        Result result = lab().run(SALON_STAFF, SALON_APP, 5, stages);

        assertThat(result).isEqualTo(new Result(Decision.EVIDENCE_FOUND, 101L, 5, 1, List.of("C6")));
    }

    @Test
    void requiresExplicitTenantVisibilityAndKeepsRoleRestrictions() {
        InMemoryStages stages = new InMemoryStages(List.of(
                new Chunk("no-visibility", 101, SALON_APP, "policy", 3, false, null, null, SALON_ROLE, 0.99),
                new Chunk("no-store", 101, SALON_APP, "policy", 3, false, Visibility.STORE, null, SALON_ROLE, 0.98),
                new Chunk("inconsistent-tenant", 101, SALON_APP, "policy", 3, false, Visibility.TENANT,
                        SALON_STORE, SALON_ROLE, 0.97),
                new Chunk("manager-only", 101, SALON_APP, "policy", 3, false, Visibility.TENANT,
                        null, new Role(SALON, MANAGER), 0.96),
                new Chunk("no-role", 101, SALON_APP, "policy", 3, false, Visibility.TENANT, null, null, 0.95),
                new Chunk("shared-policy", 101, SALON_APP, "policy", 3, false, Visibility.TENANT,
                        null, SALON_ROLE, 0.80)
        ));

        Result result = lab().run(SALON_STAFF, SALON_APP, 6, stages);

        assertThat(result).isEqualTo(new Result(Decision.EVIDENCE_FOUND, 101L, 6, 1, List.of("shared-policy")));
    }

    @Test
    void intersectsBothBusinessAndPlatformScopes() {
        Identity businessScope = new Identity(SALON, 7, Set.of(STAFF, MANAGER), Set.of(11L, 12L));
        AppGrant platformScope = new AppGrant(SALON, 101, SALON_APP, Set.of(STAFF), Set.of(11L, 13L),
                Map.of("policy", 3));
        InMemoryStages stages = new InMemoryStages(List.of(
                CANDIDATES.get(2),
                CANDIDATES.get(3),
                salonChunk("platform-only-store", SALON_APP, 101, 13, STAFF, false, 0.94),
                CANDIDATES.get(5)
        ));

        Result result = new KnowledgeScopeLab(MAPPINGS, APPLICATIONS, List.of(platformScope))
                .run(businessScope, SALON_APP, 4, stages);

        assertThat(result).isEqualTo(new Result(Decision.EVIDENCE_FOUND, 101L, 4, 1, List.of("C6")));
    }

    @Test
    void rejectsEmptyIntersectionsAndUnusableApplicationsBeforeAnyStage() {
        assertDenied(lab(), new Identity(SALON, 7, Set.of(MANAGER), Set.of(11L)), SALON_APP);
        assertDenied(lab(), new Identity(SALON, 7, Set.of(STAFF), Set.of(12L)), SALON_APP);
        assertDenied(lab(), SALON_STAFF, "closed-policy");
        assertDenied(lab(), SALON_STAFF, "unknown-app");
        assertDenied(lab(), SALON_STAFF, null);
        AppGrant withoutPublishedKnowledge = new AppGrant(SALON, 101, SALON_APP, Set.of(STAFF), Set.of(11L), Map.of());
        assertDenied(new KnowledgeScopeLab(MAPPINGS, APPLICATIONS, List.of(withoutPublishedKnowledge)),
                SALON_STAFF, SALON_APP);
    }

    @ParameterizedTest
    @MethodSource("invalidIdentities")
    void rejectsMissingOrUnknownIdentityScopeBeforeAnyStage(Identity identity) {
        assertDenied(lab(), identity, SALON_APP);
    }

    private static Stream<Identity> invalidIdentities() {
        return Stream.of(
                null,
                new Identity(null, 7, Set.of(STAFF), Set.of(11L)),
                new Identity(new ClientTenant(" ", 1), 7, Set.of(STAFF), Set.of(11L)),
                new Identity(new ClientTenant("salon", 0), 7, Set.of(STAFF), Set.of(11L)),
                new Identity(SALON, 0, Set.of(STAFF), Set.of(11L)),
                new Identity(SALON, 7, null, Set.of(11L)),
                new Identity(SALON, 7, Set.of(), Set.of(11L)),
                new Identity(SALON, 7, Set.of(STAFF, "UNKNOWN"), Set.of(11L)),
                new Identity(SALON, 7, Set.of(STAFF), null),
                new Identity(SALON, 7, Set.of(STAFF), Set.of()),
                new Identity(SALON, 7, Set.of(STAFF), Set.of(0L))
        );
    }

    @Test
    void requiresAnUnambiguousActiveMappingForTheExactClientAndTenant() {
        assertDenied(new KnowledgeScopeLab(List.of(new TenantMapping(ERP, 202, true)), APPLICATIONS, GRANTS),
                SALON_STAFF, SALON_APP);
        assertDenied(new KnowledgeScopeLab(List.of(new TenantMapping(SALON, 101, false)), APPLICATIONS, GRANTS),
                SALON_STAFF, SALON_APP);
        assertDenied(new KnowledgeScopeLab(List.of(
                new TenantMapping(SALON, 101, true), new TenantMapping(SALON, 202, true)), APPLICATIONS, GRANTS),
                SALON_STAFF, SALON_APP);

        KnowledgeScopeLab lab = new KnowledgeScopeLab(List.of(
                new TenantMapping(SALON, 101, true), new TenantMapping(SALON, 202, false)), APPLICATIONS, GRANTS);
        assertThat(lab.run(SALON_STAFF, SALON_APP, 1, new InMemoryStages(CANDIDATES)).tenantId()).isEqualTo(101L);
    }

    @Test
    void recordsZeroVectorRetrievalAndChatCallsForMissingIdentity() {
        InMemoryStages stages = new InMemoryStages(CANDIDATES);

        Result result = lab().run(null, SALON_APP, 1, stages);

        assertDenial(result, stages);
        printResult("missing identity", result, stages);
    }

    private static KnowledgeScopeLab lab() {
        return new KnowledgeScopeLab(MAPPINGS, APPLICATIONS, GRANTS);
    }

    private static AppGrant grant(ClientTenant source, long tenantId, String appId) {
        return new AppGrant(source, tenantId, appId, Set.of(STAFF), Set.of(11L), Map.of("policy", 3));
    }

    private static Chunk salonChunk(String id, String appId, long tenantId, long storeId,
                                    String role, boolean withdrawn, double score) {
        return new Chunk(id, tenantId, appId, "policy", 3, withdrawn, Visibility.STORE,
                new Store(SALON, storeId), new Role(SALON, role), score);
    }

    private static void assertDenied(KnowledgeScopeLab lab, Identity identity, String appId) {
        InMemoryStages stages = new InMemoryStages(CANDIDATES);
        assertDenial(lab.run(identity, appId, 1, stages), stages);
    }

    private static void assertDenial(Result result, InMemoryStages stages) {
        assertThat(result).isEqualTo(new Result(Decision.DENIED, null, 0, 0, List.of()));
        assertThat(stages.calls()).isEqualTo(new Calls(0, 0, 0));
        assertThat(stages.chatEvidence()).isEmpty();
    }

    private static void printResult(String scenario, Result result, InMemoryStages stages) {
        Calls calls = stages.calls();
        System.out.printf("%s | %s | tenant=%s | %d -> %d -> %s | embedding=%d retrieval=%d chat=%d%n",
                scenario, result.decision(), result.tenantId(), result.candidates(), result.visible(), result.hits(),
                calls.embedding(), calls.retrieval(), calls.chat());
    }
}

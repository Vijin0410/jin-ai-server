package com.wangjin.ai.runtime;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** 只用合成数据演示授权与检索的执行顺序。 */
record KnowledgeScopeLab(List<TenantMapping> mappings, Map<String, Application> applications, List<AppGrant> grants) {

    private static final Set<String> KNOWN_ROLES = Set.of("STORE_STAFF", "STORE_MANAGER");

    record ClientTenant(String clientId, long externalTenantId) {}
    record TenantMapping(ClientTenant source, long tenantId, boolean active) {}

    // 上游已经验证的身份。实验中的角色、门店和用户编号都属于 source。
    record Identity(ClientTenant source, long userId, Set<String> roles, Set<Long> stores) {}
    record Application(long tenantId, boolean active) {}
    record AppGrant(ClientTenant source, long tenantId, String appId, Set<String> roles,
                    Set<Long> stores, Map<String, Integer> publishedVersions) {}

    record Store(ClientTenant source, long id) {}
    record Role(ClientTenant source, String name) {}
    enum Visibility { TENANT, STORE }
    record Chunk(String id, long tenantId, String appId, String library, int version, boolean withdrawn,
                 Visibility visibility, Store store, Role role, double score) {}

    enum Decision { DENIED, NO_EVIDENCE, EVIDENCE_FOUND }
    record Result(Decision decision, Long tenantId, int candidates, int visible, List<String> hits) {}
    record Calls(int embedding, int retrieval, int chat) {}

    static final class InMemoryStages {
        private final List<Chunk> candidates;
        private int embeddingCalls;
        private int retrievalCalls;
        private int chatCalls;
        private List<String> chatEvidence = List.of();

        InMemoryStages(List<Chunk> candidates) {
            this.candidates = List.copyOf(candidates);
        }

        void embedQuestion() {
            embeddingCalls++;
        }

        List<Chunk> loadCandidates() {
            retrievalCalls++;
            return candidates;
        }

        void chat(List<String> evidence) {
            chatCalls++;
            chatEvidence = List.copyOf(evidence);
        }

        Calls calls() {
            return new Calls(embeddingCalls, retrievalCalls, chatCalls);
        }

        List<String> chatEvidence() {
            return chatEvidence;
        }
    }

    private record Scope(ClientTenant source, long tenantId, String appId, Set<String> roles,
                         Set<Long> stores, Map<String, Integer> publishedVersions) {

        boolean canRead(Chunk chunk) {
            if (chunk.tenantId() != tenantId || !appId.equals(chunk.appId()) || chunk.withdrawn()
                    || chunk.visibility() == null
                    || chunk.library() == null
                    || !Integer.valueOf(chunk.version()).equals(publishedVersions.get(chunk.library()))) {
                return false;
            }
            Role role = chunk.role();
            if (role == null || !source.equals(role.source()) || !roles.contains(role.name())) {
                return false;
            }
            Store store = chunk.store();
            return switch (chunk.visibility()) {
                case TENANT -> store == null;
                case STORE -> store != null && source.equals(store.source()) && stores.contains(store.id());
            };
        }
    }

    Result run(Identity identity, String appId, int topK, InMemoryStages stages) {
        if (topK <= 0) {
            throw new IllegalArgumentException("topK must be positive");
        }
        Scope scope = authorize(identity, appId);
        if (scope == null) {
            return new Result(Decision.DENIED, null, 0, 0, List.of());
        }

        stages.embedQuestion();
        List<Chunk> candidates = stages.loadCandidates();
        List<Chunk> visible = candidates.stream()
                .filter(scope::canRead)
                .toList();
        List<String> hits = visible.stream()
                .sorted(Comparator.comparingDouble(Chunk::score).reversed())
                .limit(topK)
                .map(Chunk::id)
                .toList();
        if (hits.isEmpty()) {
            return new Result(Decision.NO_EVIDENCE, scope.tenantId(), candidates.size(), visible.size(), hits);
        }
        stages.chat(hits);
        return new Result(Decision.EVIDENCE_FOUND, scope.tenantId(), candidates.size(), visible.size(), hits);
    }

    private Scope authorize(Identity identity, String appId) {
        if (!hasIdentityScope(identity) || appId == null || appId.isBlank()) {
            return null;
        }
        ClientTenant source = identity.source();
        List<TenantMapping> activeMappings = mappings.stream()
                .filter(mapping -> mapping.active() && source.equals(mapping.source()))
                .toList();
        if (activeMappings.size() != 1) {
            return null;
        }

        long tenantId = activeMappings.get(0).tenantId();
        Application application = applications.get(appId);
        if (tenantId <= 0 || application == null || !application.active() || application.tenantId() != tenantId) {
            return null;
        }
        List<AppGrant> matchingGrants = grants.stream()
                .filter(grant -> source.equals(grant.source()) && tenantId == grant.tenantId()
                        && appId.equals(grant.appId()))
                .toList();
        if (matchingGrants.size() != 1) {
            return null;
        }

        AppGrant grant = matchingGrants.get(0);
        Set<String> roles = new HashSet<>(identity.roles());
        roles.retainAll(grant.roles());
        Set<Long> stores = new HashSet<>(identity.stores());
        stores.retainAll(grant.stores());
        if (roles.isEmpty() || stores.isEmpty() || grant.publishedVersions().isEmpty()) {
            return null;
        }

        return new Scope(source, tenantId, appId, roles, stores, grant.publishedVersions());
    }

    private static boolean hasIdentityScope(Identity identity) {
        if (identity == null || identity.source() == null || identity.userId() <= 0) {
            return false;
        }
        ClientTenant source = identity.source();
        return source.clientId() != null && !source.clientId().isBlank() && source.externalTenantId() > 0
                && identity.roles() != null && !identity.roles().isEmpty()
                && identity.roles().stream().allMatch(role -> role != null && KNOWN_ROLES.contains(role))
                && identity.stores() != null && !identity.stores().isEmpty()
                && identity.stores().stream().allMatch(store -> store != null && store > 0);
    }
}

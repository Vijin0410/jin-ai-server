package com.wangjin.ai.system.config;

import com.wangjin.ai.system.model.vo.AiClientTrustVO;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.regex.Pattern;

/** 仅绑定部署端登记的信任元数据。签发方仅供服务端核对。 */
@ConfigurationProperties(prefix = "jin.ai")
public record ClientTrustProperties(List<Profile> trustProfiles) {

    public ClientTrustProperties {
        trustProfiles = trustProfiles == null ? List.of() : List.copyOf(trustProfiles);
    }

    private static final Pattern IDENTIFIER = Pattern.compile("[a-z][a-z0-9_-]{0,63}");
    private static final Pattern VERSION = Pattern.compile("[A-Za-z0-9][A-Za-z0-9_.-]{0,31}");

    public record Profile(String clientId, String trustRef, String issuer, String keyVersion) {
        private boolean complete() {
            return clientId != null && IDENTIFIER.matcher(clientId).matches()
                    && trustRef != null && IDENTIFIER.matcher(trustRef).matches()
                    && issuer != null && !issuer.isBlank() && issuer.equals(issuer.strip())
                    && keyVersion != null && VERSION.matcher(keyVersion).matches();
        }
    }

    public List<AiClientTrustVO> options() {
        return trustProfiles.stream()
                .filter(Profile::complete)
                .filter(this::unambiguous)
                .map(p -> new AiClientTrustVO(p.clientId(), p.trustRef(), p.keyVersion()))
                .toList();
    }

    private boolean unambiguous(Profile profile) {
        // 同一签发方可轮换公钥，但不能映射到两个接入方。
        int matchingReferences = 0;
        for (Profile other : trustProfiles) {
            if (profile.issuer().equals(other.issuer()) && !profile.clientId().equals(other.clientId())) {
                return false;
            }
            if (profile.trustRef().equals(other.trustRef())
                    || (profile.clientId().equals(other.clientId()) && profile.keyVersion().equals(other.keyVersion()))) {
                matchingReferences++;
            }
        }
        return matchingReferences == 1;
    }
}

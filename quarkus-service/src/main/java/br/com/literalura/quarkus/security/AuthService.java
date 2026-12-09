package br.com.literalura.quarkus.security;

import io.quarkus.elytron.security.common.BcryptUtil;
import io.smallrye.jwt.build.Jwt;
import io.quarkus.runtime.Startup;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.annotation.PostConstruct;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import br.com.literalura.quarkus.api.ApiFailure;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Set;
import java.util.UUID;

@Startup
@ApplicationScoped
public class AuthService {
    @ConfigProperty(name="v40.auth.admin") String admin;
    @ConfigProperty(name="v40.auth.user") String user;
    @ConfigProperty(name="v40.auth.admin-hash") String adminHash;
    @ConfigProperty(name="v40.auth.user-hash") String userHash;
    @PostConstruct void validate() {
        String regex="\\$2[aby]\\$12\\$[./A-Za-z0-9]{53}";
        if(admin.isBlank()||user.isBlank()||admin.equalsIgnoreCase(user)||adminHash.equals(userHash)
            ||!adminHash.matches(regex)||!userHash.matches(regex))
            throw new IllegalStateException("Invalid V4 account configuration");
    }
    public record Token(String accessToken,String tokenType,long expiresIn) {}
    public Token login(String name,String password) {
        if(password.getBytes(StandardCharsets.UTF_8).length>72) throw denied();
        boolean isAdmin=admin.equals(name);
        String hash=isAdmin?adminHash:userHash;
        boolean match=BcryptUtil.matches(password,hash);
        if(!match||(!isAdmin&&!user.equals(name))) throw denied();
        long now=Instant.now().getEpochSecond();
        String token=Jwt.issuer("https://literalura-v40.local").subject(name).upn(name)
            .audience("literalura-v40-clients").issuedAt(now).claim("nbf",now)
            .expiresAt(now+900).claim("jti",UUID.randomUUID().toString())
            .claim("roles",Set.of(isAdmin?"ROLE_ADMIN":"ROLE_USER")).sign();
        return new Token(token,"Bearer",900);
    }
    private static ApiFailure denied() {return new ApiFailure(401,"Nao autorizado","Credenciais invalidas");}
}

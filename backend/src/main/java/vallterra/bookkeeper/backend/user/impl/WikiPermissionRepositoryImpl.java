package vallterra.bookkeeper.backend.user.impl;

import lombok.RequiredArgsConstructor;
import org.jooq.DSLContext;
import org.springframework.stereotype.Repository;
import vallterra.bookkeeper.backend.user.WikiPermissionRepository;
import vallterra.bookkeeper.backend.user.WikiPermissions;

import java.util.List;
import java.util.Set;

import static org.jooq.generated.Tables.CASBIN_RULE;

@Repository
@RequiredArgsConstructor
public class WikiPermissionRepositoryImpl implements WikiPermissionRepository {

    private final DSLContext db;

    @Override
    public WikiPermissions findBySubjects(Set<String> subjects) {
        var rules = db.select(CASBIN_RULE.V2, CASBIN_RULE.V1)
                .from(CASBIN_RULE)
                .where(CASBIN_RULE.P_TYPE.eq("p"))
                .and(CASBIN_RULE.V0.in(subjects))
                .fetchGroups(CASBIN_RULE.V2, CASBIN_RULE.V1);

        return new WikiPermissions(rules.getOrDefault("view", List.of()), rules.getOrDefault("edit", List.of()));
    }

}

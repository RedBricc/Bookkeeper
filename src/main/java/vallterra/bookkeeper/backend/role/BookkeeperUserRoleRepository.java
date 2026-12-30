package vallterra.bookkeeper.backend.role;

import jakarta.validation.constraints.NotNull;

import java.util.List;

public interface BookkeeperUserRoleRepository {

    void addRole(Integer bookkeeperUserId, String role);

    List<String> getRoles(@NotNull Integer bookkeeperUserId);

}

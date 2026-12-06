package sdams.core;

import java.util.List;

/**
 * The contract between the shell and a role's module.
 *
 * A module has ONE job: list the menu entries for its role, in order. The first
 * entry is the landing screen shown right after login. The shell builds the
 * sidebar from this list and never needs to know what is inside the screens.
 *
 * Every module is created only when someone with that role logs in, and is
 * thrown away on logout. Do not keep state in static fields.
 */
public interface RoleModule {

    /**
     * @param navigator lets a screen ask the shell to open another entry of this
     *                  module. Pass it to your screens if they need it; ignore it if not.
     * @return the ordered menu entries for this role (at least one)
     */
    List<MenuEntry> getMenuEntries(Navigator navigator);
}

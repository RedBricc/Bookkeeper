package vallterra.bookkeeper.ui.component.filter;

import org.junit.jupiter.api.Test;
import vallterra.bookkeeper.ui.component.filter.component.MultiComboBoxFilter;
import vallterra.bookkeeper.ui.component.filter.component.TextFilter;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.jooq.generated.Tables.CHARACTER;
import static org.jooq.generated.Tables.QUEST;

class TextFilterTest {

    @Test
    void trimsFreeTextAndPreservesTheCaseSetting() {
        var filter = new TextFilter(CHARACTER.MAIN_CLASS);
        assertThat(filter.getLabel()).isEqualTo("Main Class");

        filter.setValue("  figHT  ");
        assertThat(filter.getCondition()).isEqualTo(CHARACTER.MAIN_CLASS.containsIgnoreCase("figHT"));

        filter.setValue("  ");
        assertThat(filter.getCondition()).isNull();

        var exactCase = new TextFilter(
                CHARACTER.MAIN_CLASS,
                FilterLabelPosition.NONE,
                true
        );
        exactCase.setValue("Fighter");
        assertThat(exactCase.getCondition()).isEqualTo(CHARACTER.MAIN_CLASS.contains("Fighter"));
    }

    @Test
    void limitsTheQueryToSelectedLocationsUntilCleared() {
        var filter = new MultiComboBoxFilter<>(QUEST.LOCATION, List.of("Eldoor", "Grendoor"));
        assertThat(filter.getCondition()).isNull();

        filter.setValue(Set.of("Eldoor"));
        assertThat(filter.getCondition()).isEqualTo(QUEST.LOCATION.in("Eldoor"));

        filter.clear();
        assertThat(filter.getCondition()).isNull();
    }

}

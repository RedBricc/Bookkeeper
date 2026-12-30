package vallterra.bookkeeper.backend.adventure;

import jakarta.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.Strings;
import org.jooq.generated.tables.pojos.Quest;
import org.mapstruct.BeanMapping;
import org.mapstruct.Condition;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface AdventureMapper {

    @BeanMapping(ignoreByDefault = true, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "name", source = "name")
    @Mapping(target = "contact", source = "contact")
    @Mapping(target = "contactLink", source = "contactLink", qualifiedByName = "wikiLink")
    @Mapping(target = "location", source = "location")
    @Mapping(target = "locationLink", source = "locationLink", qualifiedByName = "wikiLink")
    @Mapping(target = "difficulty", source = "difficulty")
    @Mapping(target = "description", source = "description")
    @Mapping(target = "dmNotes", source = "dmNotes")
    @Mapping(target = "points", source = "points")
    void applyQuest(UpdateAdventureCommand command, @MappingTarget Quest quest);

    @Condition
    default boolean isSupplied(@Nullable String value) {
        return StringUtils.isNotEmpty(value);
    }

    @Named("wikiLink")
    default String wikiLink(String value) {
        return Strings.CS.removeStart(value, "/");
    }

}

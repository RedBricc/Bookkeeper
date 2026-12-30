package vallterra.bookkeeper.backend.user;

import jakarta.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;
import org.jooq.generated.tables.pojos.Character;
import org.mapstruct.BeanMapping;
import org.mapstruct.Condition;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface CharacterMapper {

    @BeanMapping(ignoreByDefault = true, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "name", source = "name")
    @Mapping(target = "shortName", source = "shortName")
    @Mapping(target = "race", source = "race")
    @Mapping(target = "mainClass", source = "mainClass")
    @Mapping(target = "level", source = "level")
    @Mapping(target = "speed", source = "speed")
    @Mapping(target = "armorClass", source = "armorClass")
    @Mapping(target = "initiative", source = "initiative")
    @Mapping(target = "passivePerception", source = "passivePerception")
    @Mapping(target = "passiveInsight", source = "passiveInsight")
    @Mapping(target = "languages", source = "languages")
    @Mapping(target = "tools", source = "tools")
    @Mapping(target = "xp", source = "xp")
    @Mapping(target = "bio", source = "bio")
    void apply(UpdateCharacterCommand command, @MappingTarget Character character);

    @Condition
    default boolean isSupplied(@Nullable String value) {
        return StringUtils.isNotEmpty(value);
    }

}

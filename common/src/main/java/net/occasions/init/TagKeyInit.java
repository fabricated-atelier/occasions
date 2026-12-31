package net.occasions.init;

import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.occasions.OccasionsMain;
import net.occasions.occasion.OccasionType;
import net.occasions.util.IdentifierHolder;

import java.util.ArrayList;
import java.util.List;

public interface TagKeyInit {
    List<IdentifierHolder<? extends TagKey<?>>> ALL = new ArrayList<>();

    interface OccasionTags {
        List<IdentifierHolder<TagKey<OccasionType>>> ALL_OCCASION_TAGS = new ArrayList<>();

        IdentifierHolder<TagKey<OccasionType>> BENEFICIAL_FOR_ANIMALS = create("beneficial_for_animals");

        @SuppressWarnings("SameParameterValue")
        private static IdentifierHolder<TagKey<OccasionType>> create(String name) {
            Identifier id = OccasionsMain.identifierOf(name);
            TagKey<OccasionType> entry = TagKey.create(OccasionsMain.OCCASIONS_REGISTRY_KEY, id);
            IdentifierHolder<TagKey<OccasionType>> holder = new IdentifierHolder<>(id, entry);
            ALL_OCCASION_TAGS.add(holder);
            ALL.add(holder);
            return holder;
        }

        static void initialize() {
            // static initialisation
        }
    }

    static void initialize() {
        // static initialisation
        OccasionTags.initialize();
    }
}

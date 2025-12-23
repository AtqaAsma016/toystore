package com.example.wonderlandtoystore.utils;

import java.util.HashMap;
import java.util.Map;

/**
 * Utility class to map toy names/categories to image filenames.
 */
public class ImageMapper {

    private static final Map<String, String> TOY_NAME_TO_IMAGE = new HashMap<>();
    private static final Map<String, String> CATEGORY_TO_DEFAULT_IMAGE = new HashMap<>();

    static {
        // Map specific toy names to images (case-insensitive matching)
        TOY_NAME_TO_IMAGE.put("superhero captain action figure", "hero1.jpg");
        TOY_NAME_TO_IMAGE.put("space warrior deluxe set", "hero2.jpg");
        TOY_NAME_TO_IMAGE.put("ninja master figure", "hero3.jpg");
        TOY_NAME_TO_IMAGE.put("fashion diva doll", "Fashion_Diva_Doll.jpg");
        TOY_NAME_TO_IMAGE.put("baby care doll set", "Baby_Care_Doll_Set.jpg");
        TOY_NAME_TO_IMAGE.put("princess castle doll", "hero1.jpg");
        TOY_NAME_TO_IMAGE.put("family strategy game", "Family_Strategy_Game.jpg");
        TOY_NAME_TO_IMAGE.put("mystery detective game", "hero2.jpg");
        TOY_NAME_TO_IMAGE.put("classic word builder", "Classic Word Builder.jpg");
        TOY_NAME_TO_IMAGE.put("stem robot kit", "hero3.jpg");
        TOY_NAME_TO_IMAGE.put("dinosaur rex plush", "Dinosaur_Rex _Plush.jpg");
        TOY_NAME_TO_IMAGE.put("3d castle puzzle", "3D_Castle_Puzzle.jpg");
        TOY_NAME_TO_IMAGE.put("animal safari puzzle", "Animal_Sufari_Puzzle.jpg");
        TOY_NAME_TO_IMAGE.put("city construction set", "City_Construction_Set.jpg");
        TOY_NAME_TO_IMAGE.put("creative architect kit", "Creative_Architect_Kit.jpg");

        // Map categories to default images
        CATEGORY_TO_DEFAULT_IMAGE.put("action figures", "cat_action.jpg");
        CATEGORY_TO_DEFAULT_IMAGE.put("dolls", "Fashion_Diva_Doll.jpg");
        CATEGORY_TO_DEFAULT_IMAGE.put("board games", "Family Strategy Game.jpg");
        CATEGORY_TO_DEFAULT_IMAGE.put("educational", "cat_educational.jpg");
        CATEGORY_TO_DEFAULT_IMAGE.put("puzzles", "cat_puzzles.jpg");
        CATEGORY_TO_DEFAULT_IMAGE.put("stuffed animals", "cat_stuffed.jpg");
        CATEGORY_TO_DEFAULT_IMAGE.put("electronic", "cat_electronic.jpg");
        CATEGORY_TO_DEFAULT_IMAGE.put("outdoor", "cat_outdoor.jpg");

        // Age-based defaults
        CATEGORY_TO_DEFAULT_IMAGE.put("0-2 years", "age_0_2.jpg");
        CATEGORY_TO_DEFAULT_IMAGE.put("3-5 years", "age_3_5.jpg");
        CATEGORY_TO_DEFAULT_IMAGE.put("6-8 years", "age_6_8.jpg");
        CATEGORY_TO_DEFAULT_IMAGE.put("9-12 years", "age_9_12.jpg");
    }

    /**
     * Gets the image filename for a toy based on its name and category.
     */
    public static String getImageForToy(String toyName, String categoryName, String currentImageUrl) {
        // If current image is not a default placeholder, use it
        if (currentImageUrl != null && !currentImageUrl.equals("hero1.jpg")
                && !currentImageUrl.equals("hero2.jpg") && !currentImageUrl.equals("hero3.jpg")) {
            return currentImageUrl;
        }

        // Try exact toy name match (case-insensitive)
        String normalizedName = toyName.toLowerCase().trim();
        if (TOY_NAME_TO_IMAGE.containsKey(normalizedName)) {
            return TOY_NAME_TO_IMAGE.get(normalizedName);
        }

        // Try partial name matching
        for (Map.Entry<String, String> entry : TOY_NAME_TO_IMAGE.entrySet()) {
            if (normalizedName.contains(entry.getKey()) || entry.getKey().contains(normalizedName)) {
                return entry.getValue();
            }
        }

        // Try category-based default
        if (categoryName != null) {
            String normalizedCategory = categoryName.toLowerCase().trim();
            if (CATEGORY_TO_DEFAULT_IMAGE.containsKey(normalizedCategory)) {
                return CATEGORY_TO_DEFAULT_IMAGE.get(normalizedCategory);
            }
        }

        // Fallback to hero images (rotate between them)
        int hash = Math.abs(toyName.hashCode() % 3) + 1;
        return "hero" + hash + ".jpg";
    }
}

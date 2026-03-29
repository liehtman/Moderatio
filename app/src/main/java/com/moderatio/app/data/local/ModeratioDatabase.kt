package com.moderatio.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.moderatio.app.data.local.dao.DrinkCatalogDao
import com.moderatio.app.data.local.dao.SessionDao
import com.moderatio.app.data.local.entity.DrinkCategoryEntity
import com.moderatio.app.data.local.entity.DrinkLogEntity
import com.moderatio.app.data.local.entity.DrinkOptionEntity
import com.moderatio.app.data.local.entity.DrinkSubcategoryEntity
import com.moderatio.app.data.local.entity.DrinkingSessionEntity
import com.moderatio.app.data.seed.DrinkCatalogSeed

@Database(
    entities = [
        DrinkCategoryEntity::class,
        DrinkSubcategoryEntity::class,
        DrinkOptionEntity::class,
        DrinkingSessionEntity::class,
        DrinkLogEntity::class,
    ],
    version = 5,
    exportSchema = true,
)
abstract class ModeratioDatabase : RoomDatabase() {
    abstract fun drinkCatalogDao(): DrinkCatalogDao
    abstract fun sessionDao(): SessionDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // New subcategories
                db.execSQL("INSERT INTO drink_subcategories (id, category_id, name, display_order) VALUES (13, 2, 'Israeli Lager', 4)")
                db.execSQL("INSERT INTO drink_subcategories (id, category_id, name, display_order) VALUES (14, 2, 'Israeli Craft', 5)")
                db.execSQL("INSERT INTO drink_subcategories (id, category_id, name, display_order) VALUES (15, 3, 'Israeli Red', 4)")
                db.execSQL("INSERT INTO drink_subcategories (id, category_id, name, display_order) VALUES (16, 3, 'Israeli White', 5)")
                db.execSQL("INSERT INTO drink_subcategories (id, category_id, name, display_order) VALUES (17, 1, 'Arak / Anise', 5)")
                // Israeli Lager
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (27, 13, 'Goldstar', 330.0, 4.9, 143.0, 1)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (28, 13, 'Maccabee', 330.0, 5.0, 150.0, 2)")
                // Israeli Craft
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (29, 14, 'Shapira Lager', 330.0, 4.9, 143.0, 1)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (30, 14, 'Shapira IPA', 330.0, 6.5, 195.0, 2)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (31, 14, 'Alexander Blonde', 330.0, 5.3, 155.0, 3)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (32, 14, 'Alexander Green IPA', 330.0, 6.0, 180.0, 4)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (33, 14, 'Malka Pale Ale', 330.0, 5.5, 163.0, 5)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (34, 14, 'Malka IPA', 330.0, 6.2, 188.0, 6)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (35, 14, 'Jem''s IPA', 330.0, 6.0, 180.0, 7)")
                // Israeli Red
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (36, 15, 'Yarden Cabernet Sauvignon', 150.0, 14.5, 128.0, 1)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (37, 15, 'Barkan Cabernet Sauvignon', 150.0, 13.0, 115.0, 2)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (38, 15, 'Carmel Selected Red', 150.0, 13.5, 119.0, 3)")
                // Israeli White
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (39, 16, 'Yarden Sauvignon Blanc', 150.0, 13.5, 119.0, 1)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (40, 16, 'Barkan Sauvignon Blanc', 150.0, 12.5, 110.0, 2)")
                // Arak / Anise
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (41, 17, 'Elite Arak', 50.0, 40.0, 110.0, 1)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (42, 17, 'Tubi 60', 50.0, 40.0, 110.0, 2)")
            }
        }

        @Suppress("LongMethod")
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Custom category + subcategory
                db.execSQL("INSERT INTO drink_categories (id, name, display_order, icon_name) VALUES (5, 'Custom', 5, NULL)")
                db.execSQL("INSERT INTO drink_subcategories (id, category_id, name, display_order) VALUES (100, 5, 'Custom', 1)")
                // Whiskey (subcat 1)
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (43, 1, 'Maker''s Mark', 40.0, 45.0, 109.0, 4)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (44, 1, 'Wild Turkey 101', 40.0, 50.5, 122.0, 5)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (45, 1, 'Bulleit Bourbon', 40.0, 45.0, 109.0, 6)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (46, 1, 'Glenfiddich 12', 40.0, 40.0, 97.0, 7)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (47, 1, 'Chivas Regal', 40.0, 40.0, 97.0, 8)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (48, 1, 'Crown Royal', 40.0, 40.0, 97.0, 9)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (49, 1, 'Jim Beam', 40.0, 40.0, 97.0, 10)")
                // Vodka (subcat 2)
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (50, 2, 'Smirnoff', 40.0, 40.0, 97.0, 3)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (51, 2, 'Belvedere', 40.0, 40.0, 97.0, 4)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (52, 2, 'Ketel One', 40.0, 40.0, 97.0, 5)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (53, 2, 'Stolichnaya', 40.0, 40.0, 97.0, 6)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (54, 2, 'Tito''s', 40.0, 40.0, 97.0, 7)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (55, 2, 'Ciroc', 40.0, 40.0, 97.0, 8)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (56, 2, 'Finlandia', 40.0, 40.0, 97.0, 9)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (57, 2, 'Skyy', 40.0, 40.0, 97.0, 10)")
                // Tequila (subcat 3)
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (58, 3, 'Don Julio Blanco', 40.0, 40.0, 97.0, 3)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (59, 3, 'Casamigos Blanco', 40.0, 40.0, 97.0, 4)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (60, 3, 'Herradura Silver', 40.0, 40.0, 97.0, 5)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (61, 3, '1800 Silver', 40.0, 40.0, 97.0, 6)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (62, 3, 'Espolón Blanco', 40.0, 40.0, 97.0, 7)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (63, 3, 'Milagro Silver', 40.0, 40.0, 97.0, 8)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (64, 3, 'Olmeca Altos Plata', 40.0, 40.0, 97.0, 9)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (65, 3, 'Sauza Silver', 40.0, 40.0, 97.0, 10)")
                // Rum (subcat 4)
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (66, 4, 'Havana Club 3', 40.0, 40.0, 97.0, 3)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (67, 4, 'Mount Gay Eclipse', 40.0, 40.0, 97.0, 4)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (68, 4, 'Appleton Estate', 40.0, 40.0, 97.0, 5)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (69, 4, 'Malibu', 40.0, 21.0, 55.0, 6)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (70, 4, 'Sailor Jerry', 40.0, 46.0, 111.0, 7)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (71, 4, 'Kraken Black', 40.0, 40.0, 97.0, 8)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (72, 4, 'Ron Zacapa 23', 40.0, 40.0, 97.0, 9)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (73, 4, 'Diplomático Reserva', 40.0, 40.0, 97.0, 10)")
                // Arak / Anise (subcat 17)
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (74, 17, 'Arak Razzouk', 50.0, 50.0, 138.0, 3)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (75, 17, 'Ouzo 12', 50.0, 40.0, 110.0, 4)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (76, 17, 'Pastis 51', 50.0, 45.0, 124.0, 5)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (77, 17, 'Pernod', 50.0, 40.0, 110.0, 6)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (78, 17, 'Sambuca Molinari', 50.0, 42.0, 130.0, 7)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (79, 17, 'Jägermeister', 50.0, 35.0, 103.0, 8)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (80, 17, 'Arak Brun', 50.0, 40.0, 110.0, 9)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (81, 17, 'Limoncello', 50.0, 28.0, 103.0, 10)")
                // Lager (subcat 5)
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (82, 5, 'Corona Extra', 330.0, 4.5, 148.0, 4)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (83, 5, 'Carlsberg', 330.0, 5.0, 142.0, 5)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (84, 5, 'Beck''s', 330.0, 5.0, 142.0, 6)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (85, 5, 'Peroni Nastro Azzurro', 330.0, 5.1, 140.0, 7)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (86, 5, 'San Miguel', 330.0, 5.4, 156.0, 8)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (87, 5, 'Amstel', 330.0, 5.0, 142.0, 9)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (88, 5, 'Pilsner Urquell', 330.0, 4.4, 140.0, 10)")
                // IPA (subcat 6)
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (89, 6, 'Sierra Nevada Torpedo', 355.0, 7.2, 236.0, 3)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (90, 6, 'Dogfish Head 60 Minute', 355.0, 6.0, 209.0, 4)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (91, 6, 'Stone IPA', 355.0, 6.9, 226.0, 5)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (92, 6, 'Bell''s Two Hearted', 355.0, 7.0, 212.0, 6)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (93, 6, 'Founders All Day IPA', 355.0, 4.7, 147.0, 7)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (94, 6, 'BrewDog Punk IPA', 330.0, 5.4, 159.0, 8)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (95, 6, 'Ballast Point Sculpin', 355.0, 7.0, 231.0, 9)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (96, 6, 'Cigar City Jai Alai', 355.0, 7.5, 210.0, 10)")
                // Stout (subcat 7)
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (97, 7, 'Murphy''s Irish Stout', 440.0, 4.0, 176.0, 2)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (98, 7, 'Samuel Smith Oatmeal Stout', 330.0, 5.0, 180.0, 3)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (99, 7, 'Left Hand Milk Stout', 355.0, 6.0, 190.0, 4)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (100, 7, 'North Coast Old Rasputin', 355.0, 9.0, 303.0, 5)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (101, 7, 'Founders Breakfast Stout', 355.0, 8.3, 270.0, 6)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (102, 7, 'Young''s Double Chocolate', 330.0, 5.2, 172.0, 7)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (103, 7, 'Mackeson XXX', 330.0, 4.9, 162.0, 8)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (104, 7, 'Dragon Stout', 284.0, 7.5, 200.0, 9)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (105, 7, 'Beamish Irish Stout', 440.0, 4.1, 176.0, 10)")
                // Israeli Lager (subcat 13)
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (106, 13, 'Nesher', 330.0, 3.8, 115.0, 3)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (107, 13, 'Tempo Premium', 330.0, 5.0, 145.0, 4)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (108, 13, 'Carlsberg Israel', 330.0, 5.0, 142.0, 5)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (109, 13, 'Tuborg', 330.0, 5.0, 145.0, 6)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (110, 13, 'Bazelet', 330.0, 4.8, 140.0, 7)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (111, 13, 'Negev Oasis', 330.0, 4.5, 135.0, 8)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (112, 13, 'Herzl Beer', 330.0, 5.2, 150.0, 9)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (113, 13, 'BeerBazaar Lager', 330.0, 5.0, 145.0, 10)")
                // Israeli Craft (subcat 14)
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (114, 14, 'Dancing Camel IPA', 330.0, 6.5, 195.0, 8)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (115, 14, 'Negev Amber Ale', 330.0, 5.5, 163.0, 9)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (116, 14, 'BeerBazaar Pale Ale', 330.0, 5.2, 155.0, 10)")
                // Red Wine (subcat 8)
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (117, 8, 'Shiraz', 150.0, 14.0, 122.0, 4)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (118, 8, 'Malbec', 150.0, 13.5, 120.0, 5)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (119, 8, 'Tempranillo', 150.0, 13.0, 118.0, 6)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (120, 8, 'Zinfandel', 150.0, 14.5, 129.0, 7)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (121, 8, 'Sangiovese', 150.0, 13.0, 117.0, 8)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (122, 8, 'Grenache', 150.0, 14.0, 122.0, 9)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (123, 8, 'Nebbiolo', 150.0, 14.0, 122.0, 10)")
                // White Wine (subcat 9)
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (124, 9, 'Pinot Grigio', 150.0, 12.0, 112.0, 3)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (125, 9, 'Riesling', 150.0, 11.0, 110.0, 4)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (126, 9, 'Moscato', 150.0, 7.5, 130.0, 5)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (127, 9, 'Gewürztraminer', 150.0, 14.0, 123.0, 6)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (128, 9, 'Viognier', 150.0, 13.5, 121.0, 7)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (129, 9, 'Chenin Blanc', 150.0, 12.5, 115.0, 8)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (130, 9, 'Grüner Veltliner', 150.0, 12.0, 112.0, 9)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (131, 9, 'Albariño', 150.0, 12.5, 115.0, 10)")
                // Rosé (subcat 10)
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (132, 10, 'White Zinfandel', 150.0, 10.0, 105.0, 2)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (133, 10, 'Pinot Noir Rosé', 150.0, 12.0, 112.0, 3)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (134, 10, 'Grenache Rosé', 150.0, 12.5, 114.0, 4)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (135, 10, 'Tempranillo Rosé', 150.0, 12.0, 111.0, 5)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (136, 10, 'Sangiovese Rosé', 150.0, 12.0, 112.0, 6)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (137, 10, 'Syrah Rosé', 150.0, 12.5, 114.0, 7)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (138, 10, 'Mourvèdre Rosé', 150.0, 13.0, 117.0, 8)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (139, 10, 'Merlot Rosé', 150.0, 12.0, 112.0, 9)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (140, 10, 'Cinsault Rosé', 150.0, 11.5, 108.0, 10)")
                // Israeli Red (subcat 15)
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (141, 15, 'Recanati Reserve Cab', 150.0, 13.5, 119.0, 4)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (142, 15, 'Psagot Edom', 150.0, 14.5, 128.0, 5)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (143, 15, 'Dalton Reserve Cab', 150.0, 14.5, 128.0, 6)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (144, 15, 'Gamla Cabernet Sauvignon', 150.0, 14.0, 123.0, 7)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (145, 15, 'Tzora Misty Hills', 150.0, 14.0, 123.0, 8)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (146, 15, 'Domaine du Castel', 150.0, 14.5, 128.0, 9)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (147, 15, 'Ella Valley Cab', 150.0, 14.0, 123.0, 10)")
                // Israeli White (subcat 16)
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (148, 16, 'Recanati Sauvignon Blanc', 150.0, 13.0, 115.0, 3)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (149, 16, 'Carmel Selected White', 150.0, 12.5, 112.0, 4)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (150, 16, 'Dalton Sauvignon Blanc', 150.0, 12.5, 112.0, 5)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (151, 16, 'Gamla Chardonnay', 150.0, 13.5, 119.0, 6)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (152, 16, 'Tabor Adama Chardonnay', 150.0, 13.0, 115.0, 7)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (153, 16, 'Ella Valley Sauvignon Blanc', 150.0, 12.5, 112.0, 8)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (154, 16, 'Jezreel Valley Chardonnay', 150.0, 13.5, 119.0, 9)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (155, 16, 'Pelter Sauvignon Blanc', 150.0, 13.0, 115.0, 10)")
                // Classic cocktails (subcat 11)
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (156, 11, 'Manhattan', 90.0, 30.0, 187.0, 4)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (157, 11, 'Martini', 90.0, 30.0, 176.0, 5)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (158, 11, 'Daiquiri', 150.0, 20.0, 186.0, 6)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (159, 11, 'Whiskey Sour', 150.0, 15.0, 165.0, 7)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (160, 11, 'Cosmopolitan', 150.0, 20.0, 200.0, 8)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (161, 11, 'Sidecar', 120.0, 25.0, 200.0, 9)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (162, 11, 'Gimlet', 120.0, 22.0, 178.0, 10)")
                // Tropical cocktails (subcat 12)
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (163, 12, 'Mai Tai', 240.0, 13.0, 306.0, 3)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (164, 12, 'Tequila Sunrise', 240.0, 10.0, 232.0, 4)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (165, 12, 'Blue Lagoon', 210.0, 12.0, 235.0, 5)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (166, 12, 'Bahama Mama', 270.0, 10.0, 280.0, 6)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (167, 12, 'Zombie', 270.0, 15.0, 320.0, 7)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (168, 12, 'Hurricane', 240.0, 12.0, 290.0, 8)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (169, 12, 'Planter''s Punch', 240.0, 12.0, 250.0, 9)")
                db.execSQL("INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (170, 12, 'Dark ''n Stormy', 210.0, 10.0, 220.0, 10)")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Change all beer default volumes to 500ml, recalculate calories proportionally
                // Beer subcategories: 5 (Lager), 6 (IPA), 7 (Stout), 13 (Israeli Lager), 14 (Israeli Craft)
                db.execSQL(
                    """
                    UPDATE drink_options
                    SET calories_per_serving = ROUND(calories_per_serving * (500.0 / default_volume_ml), 0),
                        default_volume_ml = 500.0
                    WHERE subcategory_id IN (5, 6, 7, 13, 14)
                    """,
                )
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Add "Other" subcategory to each real category
                db.execSQL("INSERT INTO drink_subcategories (id, category_id, name, display_order) VALUES (19, 1, 'Other', 6)")
                db.execSQL("INSERT INTO drink_subcategories (id, category_id, name, display_order) VALUES (20, 2, 'Other', 6)")
                db.execSQL("INSERT INTO drink_subcategories (id, category_id, name, display_order) VALUES (21, 3, 'Other', 6)")
                db.execSQL("INSERT INTO drink_subcategories (id, category_id, name, display_order) VALUES (22, 4, 'Other', 3)")
                // Move existing custom drinks from subcategory 100 to proper "Other" by ABV
                db.execSQL(
                    """
                    UPDATE drink_options SET subcategory_id =
                        CASE
                            WHEN abv_percent >= 20.0 THEN 19
                            WHEN abv_percent >= 8.0 THEN 21
                            ELSE 20
                        END
                    WHERE subcategory_id = 100
                    """,
                )
            }
        }

        fun create(context: Context): ModeratioDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                ModeratioDatabase::class.java,
                "moderatio.db",
            )
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                .addCallback(SeedCallback())
                .build()
        }
    }

    private class SeedCallback : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            // Seed reference data on first database creation using raw SQL.
            // This runs synchronously inside the DB creation transaction,
            // so there's no race condition with the DAO instance.
            for (cat in DrinkCatalogSeed.categories) {
                db.execSQL(
                    "INSERT INTO drink_categories (id, name, display_order, icon_name) VALUES (?, ?, ?, ?)",
                    arrayOf(cat.id, cat.name, cat.displayOrder, cat.iconName),
                )
            }
            for (sub in DrinkCatalogSeed.subcategories) {
                db.execSQL(
                    "INSERT INTO drink_subcategories (id, category_id, name, display_order) VALUES (?, ?, ?, ?)",
                    arrayOf(sub.id, sub.categoryId, sub.name, sub.displayOrder),
                )
            }
            for (opt in DrinkCatalogSeed.options) {
                db.execSQL(
                    "INSERT INTO drink_options (id, subcategory_id, name, default_volume_ml, abv_percent, calories_per_serving, display_order) VALUES (?, ?, ?, ?, ?, ?, ?)",
                    arrayOf(opt.id, opt.subcategoryId, opt.name, opt.defaultVolumeMl, opt.abvPercent, opt.caloriesPerServing, opt.displayOrder),
                )
            }
        }
    }
}

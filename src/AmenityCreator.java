import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class AmenityCreator
{
    private static List<Amenity> amenities = new ArrayList<>();

    public static void createAllAmenities()
    {
        createEssentialServices();
        createFoodAndDrink();
        createRetailAndShopping();
        createEntertainmentAndLeisure();
        createFinanceAndBusiness();
    }

    private static void createEssentialServices()
    {
        Map<String, Integer> essentialServicesCounts = new HashMap<>();
        essentialServicesCounts.put("parking", 35);
        essentialServicesCounts.put("college", 2);
        essentialServicesCounts.put("place_of_worship", 9);
        essentialServicesCounts.put("fuel", 18);
        essentialServicesCounts.put("school", 27);
        essentialServicesCounts.put("courthouse", 1);
        essentialServicesCounts.put("social_facility", 1);
        essentialServicesCounts.put("nursing_home", 1);
        essentialServicesCounts.put("bench", 203);
        essentialServicesCounts.put("taxi", 1);
        essentialServicesCounts.put("clock", 2);
        essentialServicesCounts.put("dentist", 2);
        essentialServicesCounts.put("charging_station", 35);
        essentialServicesCounts.put("toilets", 8);
        essentialServicesCounts.put("bicycle_parking", 54);
        essentialServicesCounts.put("doctors", 3);
        essentialServicesCounts.put("pharmacy", 7);
        essentialServicesCounts.put("waste_basket", 140);
        essentialServicesCounts.put("shower", 1);
        essentialServicesCounts.put("shelter", 1);
        essentialServicesCounts.put("university", 10);
        essentialServicesCounts.put("brothel", 1);
        essentialServicesCounts.put("resthouse", 2);
        essentialServicesCounts.put("prep_school", 1);
        essentialServicesCounts.put("library", 4);
        essentialServicesCounts.put("hospital", 2);
        essentialServicesCounts.put("townhall", 1);
        essentialServicesCounts.put("car_wash", 4);
        essentialServicesCounts.put("parking_entrance", 27);
        essentialServicesCounts.put("post_office", 8);
        essentialServicesCounts.put("post_box", 36);
        essentialServicesCounts.put("luggage_locker", 1);
        essentialServicesCounts.put("recycling", 47);
        essentialServicesCounts.put("veterinary", 1);
        essentialServicesCounts.put("fire_station", 2);
        essentialServicesCounts.put("police", 1);
        essentialServicesCounts.put("childcare", 3);
        essentialServicesCounts.put("parking_space", 2);
        essentialServicesCounts.put("moped_parking", 3);
        essentialServicesCounts.put("clinic", 6);
        essentialServicesCounts.put("sanitary_dump_station", 1);
        essentialServicesCounts.put("chemist", 22);
        essentialServicesCounts.put("medical_supply", 1);
        essentialServicesCounts.put("optician", 14);

        createAmenities(essentialServicesCounts, "Essential Services");
    }

    private static void createFoodAndDrink()
    {
        Map<String, Integer> foodAndDrinkCounts = new HashMap<>();
        foodAndDrinkCounts.put("drinking_water", 16);
        foodAndDrinkCounts.put("restaurant", 186);
        foodAndDrinkCounts.put("cafe", 52);
        foodAndDrinkCounts.put("bar", 19);
        foodAndDrinkCounts.put("pub", 25);
        foodAndDrinkCounts.put("food_court", 2);
        foodAndDrinkCounts.put("fast_food", 54);
        foodAndDrinkCounts.put("ice_cream", 5);
        foodAndDrinkCounts.put("bakery", 19);
        foodAndDrinkCounts.put("butcher", 7);
        foodAndDrinkCounts.put("confectionery", 6);
        foodAndDrinkCounts.put("greengrocer", 6);
        foodAndDrinkCounts.put("supermarket", 32);
        foodAndDrinkCounts.put("convenience", 10);
        foodAndDrinkCounts.put("deli", 6);
        foodAndDrinkCounts.put("beverages", 2);
        foodAndDrinkCounts.put("alcohol", 9);
        foodAndDrinkCounts.put("chocolate", 4);
        foodAndDrinkCounts.put("water_point", 1);

        createAmenities(foodAndDrinkCounts, "Food and Drink");
    }

    private static void createRetailAndShopping()
    {
        Map<String, Integer> retailAndShoppingCounts = new HashMap<>();
        retailAndShoppingCounts.put("variety_store", 5);
        retailAndShoppingCounts.put("bag", 5);
        retailAndShoppingCounts.put("paint", 1);
        retailAndShoppingCounts.put("clothes", 233);
        retailAndShoppingCounts.put("shoes", 48);
        retailAndShoppingCounts.put("jewelry", 28);
        retailAndShoppingCounts.put("watches", 1);
        retailAndShoppingCounts.put("accessories", 2);
        retailAndShoppingCounts.put("baby_goods", 1);
        retailAndShoppingCounts.put("bed", 2);
        retailAndShoppingCounts.put("furniture", 8);
        retailAndShoppingCounts.put("interior_decoration", 15);
        retailAndShoppingCounts.put("houseware", 3);
        retailAndShoppingCounts.put("electronics", 6);
        retailAndShoppingCounts.put("computer", 2);
        retailAndShoppingCounts.put("mobile_phone", 6);
        retailAndShoppingCounts.put("car_repair", 5);
        retailAndShoppingCounts.put("car_parts", 1);
        retailAndShoppingCounts.put("car", 10);
        retailAndShoppingCounts.put("bicycle", 12);
        retailAndShoppingCounts.put("bicycle_rental", 2);
        retailAndShoppingCounts.put("beauty", 6);
        retailAndShoppingCounts.put("hairdresser", 20);
        retailAndShoppingCounts.put("massage", 1);
        retailAndShoppingCounts.put("perfumery", 6);
        retailAndShoppingCounts.put("cosmetics", 7);
        retailAndShoppingCounts.put("gift", 8);
        retailAndShoppingCounts.put("craft", 1);
        retailAndShoppingCounts.put("art", 5);
        retailAndShoppingCounts.put("antiques", 2);
        retailAndShoppingCounts.put("second_hand", 4);
        retailAndShoppingCounts.put("books", 7);
        retailAndShoppingCounts.put("newsagent", 4);
        retailAndShoppingCounts.put("pet", 1);
        retailAndShoppingCounts.put("car_rental", 4);
        retailAndShoppingCounts.put("vending_machine", 31);
        retailAndShoppingCounts.put("ice", 1);
        retailAndShoppingCounts.put("music", 2);
        retailAndShoppingCounts.put("charity", 1);
        retailAndShoppingCounts.put("florist", 7);
        retailAndShoppingCounts.put("stationery", 2);
        retailAndShoppingCounts.put("tobaco", 1);
        retailAndShoppingCounts.put("storage_rental", 1);
        retailAndShoppingCounts.put("mall", 1);
        retailAndShoppingCounts.put("drugs_paraphernalia", 1);
        retailAndShoppingCounts.put("vacant", 8);
        retailAndShoppingCounts.put("hifi", 1);
        retailAndShoppingCounts.put("fabric", 1);
        retailAndShoppingCounts.put("carpet", 1);
        retailAndShoppingCounts.put("erotic", 1);
        retailAndShoppingCounts.put("curtain", 1);
        retailAndShoppingCounts.put("wine", 3);
        retailAndShoppingCounts.put("party", 3);
        retailAndShoppingCounts.put("pawnbroker", 1);
        retailAndShoppingCounts.put("department_store", 4);
        retailAndShoppingCounts.put("hairdresser_supply", 1);
        retailAndShoppingCounts.put("hearing_aids", 2);
        retailAndShoppingCounts.put("wholesale", 1);
        retailAndShoppingCounts.put("laundry", 4);
        retailAndShoppingCounts.put("garden_centre", 3);
        retailAndShoppingCounts.put("kitchen", 1);
        retailAndShoppingCounts.put("nutrition_supplements", 1);
        retailAndShoppingCounts.put("doityourself", 3);
        retailAndShoppingCounts.put("toys", 3);
        retailAndShoppingCounts.put("sports", 2);
        retailAndShoppingCounts.put("ticket", 3);
        retailAndShoppingCounts.put("cannabis", 4);
        retailAndShoppingCounts.put("photo", 2);
        retailAndShoppingCounts.put("outdoor", 2);
        retailAndShoppingCounts.put("pastry", 4);
        retailAndShoppingCounts.put("coffee", 4);
        retailAndShoppingCounts.put("soft_drugs", 7);
        retailAndShoppingCounts.put("dry_cleaning", 1);
        retailAndShoppingCounts.put("kiosk", 1);

        createAmenities(retailAndShoppingCounts, "Retail and Shopping");
    }

    private static void createEntertainmentAndLeisure()
    {
        Map<String, Integer> entertainmentAndLeisureCounts = new HashMap<>();
        entertainmentAndLeisureCounts.put("fountain", 9);
        entertainmentAndLeisureCounts.put("theatre", 5);
        entertainmentAndLeisureCounts.put("cinema", 1);
        entertainmentAndLeisureCounts.put("arts_centre", 1);
        entertainmentAndLeisureCounts.put("nightclub", 2);
        entertainmentAndLeisureCounts.put("casino", 1);
        entertainmentAndLeisureCounts.put("viewpoint", 21);
        entertainmentAndLeisureCounts.put("zoo", 2);
        entertainmentAndLeisureCounts.put("attraction", 15);
        entertainmentAndLeisureCounts.put("hunting_stand", 6);
        entertainmentAndLeisureCounts.put("guest_house", 5);
        entertainmentAndLeisureCounts.put("hostel", 2);
        entertainmentAndLeisureCounts.put("hotel", 39);
        entertainmentAndLeisureCounts.put("apartment", 2);
        entertainmentAndLeisureCounts.put("caravan_site", 1);
        entertainmentAndLeisureCounts.put("museum", 10);
        entertainmentAndLeisureCounts.put("gallery", 1);
        entertainmentAndLeisureCounts.put("artwork", 92);
        entertainmentAndLeisureCounts.put("binoculars", 3);
        entertainmentAndLeisureCounts.put("photo_booth", 1);
        entertainmentAndLeisureCounts.put("community_centre", 4);
        entertainmentAndLeisureCounts.put("public_bookcase", 1);
        entertainmentAndLeisureCounts.put("tea", 1);
        entertainmentAndLeisureCounts.put("information", 70);


        createAmenities(entertainmentAndLeisureCounts, "Entertainment and Leisure");
    }

    private static void createFinanceAndBusiness()
    {
        Map<String, Integer> financeAndBusinessCounts = new HashMap<>();
        financeAndBusinessCounts.put("bank", 8);
        financeAndBusinessCounts.put("atm", 18);
        financeAndBusinessCounts.put("bureau_de_change", 1);
        financeAndBusinessCounts.put("marketplace", 1);
        financeAndBusinessCounts.put("market", 1);

        createAmenities(financeAndBusinessCounts, "Finance and Business");
    }

    private static void createAmenities(Map<String, Integer> counts, String category)
    {
        for (Map.Entry<String, Integer> entry : counts.entrySet())
        {
            String type = entry.getKey();
            int count = entry.getValue();
            Amenity amenity = new Amenity(type, category, count);
            amenities.add(amenity);
        }
    }

    public static List<Amenity> getAllAmenities()
    {
        return new ArrayList<>(amenities);
    }

    public List<Amenity> getAmenitiesByCategory(String category)
    {
        List<Amenity> result = new ArrayList<>();
        for (Amenity amenity : amenities)
        {
            if (amenity.getCategory().equals(category))
            {
                result.add(amenity);
            }
        }
        return result;
    }
    public static Map<String, Integer> countAmenitiesByCategory() {
        Map<String, Integer> categoryCounts = new HashMap<>();
        for (Amenity amenity : amenities) {
            String category = amenity.getCategory();
            categoryCounts.put(category, categoryCounts.getOrDefault(category, 0) + 1);
        }
        return categoryCounts;
    }
    public static void main(String[] args) {
        createAllAmenities();
        Map<String, Integer> counts = countAmenitiesByCategory();
        System.out.println(counts);
    }
}
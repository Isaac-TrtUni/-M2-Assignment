package dogapi;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.*;

/**
 * BreedFetcher implementation that relies on the dog.ceo API.
 * Note that all failures get reported as BreedNotFoundException
 * exceptions to align with the requirements of the BreedFetcher interface.
 */
public class DogApiBreedFetcher implements BreedFetcher {
    private final OkHttpClient client = new OkHttpClient();

    /**
     * Fetch the list of sub breeds for the given breed from the dog.ceo API.
     * @param breed the breed to fetch sub breeds for
     * @return list of sub breeds for the given breed
     * @throws BreedNotFoundException if the breed does not exist (or if the API call fails for any reason)
     */
    private static final String API_URL = "https://dog.ceo/api/breed/";
    @Override
    public List<String> getSubBreeds(String breed) throws BreedNotFoundException{
        String url = API_URL + breed.toLowerCase() + "/list";
        final Request request = new Request.Builder()
                .url(url)
                .build();
        try (Response response = client.newCall(request).execute()){
            if (!response.isSuccessful() || response.body() == null){
                throw new BreedNotFoundException("HTTP error fetching sub-breeds for " +breed);
            }
            String body = response.body().string();
            JSONObject json = new JSONObject(body);

            if (!json.getString("status").equals("success")){
                throw new BreedNotFoundException("Your breed, " +breed+ ", not found: " + json.optString("message", "API error"));
            }

            JSONArray subBreeds = json.optJSONArray("message");
            List <String> subBreedList = new ArrayList<>();
            if (subBreeds != null){
                for (int i = 0; i < subBreeds.length(); i++){
                    subBreedList.add(subBreeds.getString(i));
                }
            }

            return subBreedList;
        } catch (IOException e){
            throw new BreedNotFoundException("Could not fetch sub-breeds for " +breed);
        }
        // return statement included so that the starter code can compile and run.
    }
}
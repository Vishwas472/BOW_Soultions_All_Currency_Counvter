package currency.converter.all.currency.exchange.rate.Interface;

import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface FrankfurterApi {
    @GET("{dateRange}")
    Call<JsonObject> getRates(
            @Path(value = "dateRange", encoded = true) String dateRange,
            @Query("from") String from,
            @Query("to") String to
    );

    @GET("currencies")
    Call<JsonObject> getCurrencies();
}

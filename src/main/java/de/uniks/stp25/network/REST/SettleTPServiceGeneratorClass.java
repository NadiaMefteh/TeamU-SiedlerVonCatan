package de.uniks.stp25.network.REST;

import de.uniks.stp25.service.TokenStorage;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava3.RxJava3CallAdapterFactory;
import retrofit2.converter.gson.GsonConverterFactory;

import static de.uniks.stp25.util.Constants.BASE_URL;

public class SettleTPServiceGeneratorClass {

    /**
     * A static instance of {@link Retrofit.Builder} configured with a base URL and a Gson converter factory.
     * This builder is used to create Retrofit instances for making network requests.
     * It is initialized with:
     * - A predefined base URL.
     * - A Gson converter factory to handle JSON data serialization and deserialization.
     */
    private final static Retrofit.Builder builder
            = new Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .addCallAdapterFactory(RxJava3CallAdapterFactory.create());

    private static Retrofit retrofit;

    static {
        builder.build();
    }

    private final static OkHttpClient.Builder httpClient
            = new OkHttpClient.Builder();
    private static OkHttpClient okHttpClient = httpClient.build();

    private final static HttpLoggingInterceptor logging
            = new HttpLoggingInterceptor()
            .setLevel(HttpLoggingInterceptor.Level.BASIC);                      // Logging for troubleshooting

    static {
        builder.client(okHttpClient);
        retrofit = builder.build();
    }

    /**
     * Creates a Retrofit service instance of the specified type, with an optional authorization token.
     * If a token is provided, it configures the HTTP client to include the token in the "Authorization" header
     * for all requests made using the service.
     *
     * @param <S>          the type of the Retrofit service to be created
     * @param serviceClass the class type of the Retrofit service interface
     * @param tokenStorage       contains the authorization token to be included in the header of each request
     *                     (if null, no token is added to the requests)
     * @return an implementation of the specified Retrofit service interface
     */
    public static <S> S createService(Class<S> serviceClass, final TokenStorage tokenStorage) {
        if (tokenStorage.getToken() != null) {
            if (!httpClient.interceptors().isEmpty()) {
                httpClient.interceptors().clear();
            }

            httpClient.addInterceptor(chain -> {
                Request original = chain.request();
                Request request = original.newBuilder()
                        .header("Authorization", "Bearer " + tokenStorage.getToken())
                        .build();
                return chain.proceed(request);
            });

            if (!httpClient.interceptors().contains(logging)) {
                httpClient.addInterceptor(logging);
            }
            okHttpClient = httpClient.build();
            builder.client(okHttpClient);
            retrofit = builder.build();
        }
        return retrofit.create(serviceClass);
    }
    public static void shutdownClient() {
        if (okHttpClient != null) {
            System.out.println("Shutting down OkHttp client...");
            okHttpClient.dispatcher().cancelAll();
            okHttpClient.dispatcher().executorService().shutdown();
            okHttpClient.connectionPool().evictAll();
        }
    }
}
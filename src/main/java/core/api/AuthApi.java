package core.api;

import core.dto.LoginRequest;
import core.dto.LoginResponse;
import core.dto.RegistroRequest;
import core.dto.UsuarioDto;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface AuthApi {

    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @POST("auth/registro")
    Call<UsuarioDto> registro(@Body RegistroRequest request);
}
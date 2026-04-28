package core.api;

import core.dto.UsuarioDto;
import retrofit2.Call;
import retrofit2.http.GET;

public interface UsuarioApi {

    @GET("usuarios/me")
    Call<UsuarioDto> getUsuarioActual();
}
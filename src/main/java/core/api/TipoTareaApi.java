package core.api;

import core.dto.CrearTipoTareaRequest;
import core.dto.TipoTareaDto;
import retrofit2.Call;
import retrofit2.http.*;

import java.util.List;

public interface TipoTareaApi {

    @GET("tipos-tarea")
    Call<List<TipoTareaDto>> listar();

    @POST("tipos-tarea")
    Call<TipoTareaDto> crear(@Body CrearTipoTareaRequest request);

    @DELETE("tipos-tarea/{id}")
    Call<Void> eliminar(@Path("id") Long id);
}
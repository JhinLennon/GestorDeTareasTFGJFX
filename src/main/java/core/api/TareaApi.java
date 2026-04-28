package core.api;

import core.dto.TareaDto;
import core.dto.CrearTareaRequest;
import core.dto.ActualizarTareaRequest;
import retrofit2.Call;
import retrofit2.http.*;

import java.util.List;

public interface TareaApi {

    @GET("tareas")
    Call<List<TareaDto>> getTareas();

    @POST("tareas")
    Call<TareaDto> crearTarea(@Body CrearTareaRequest request);

    @PATCH("tareas/{id}")
    Call<TareaDto> actualizarTarea(
            @Path("id") Long id,
            @Body ActualizarTareaRequest request
    );

    @PATCH("tareas/{id}/completar")
    Call<Void> completar(@Path("id") Long id);

    @PATCH("tareas/{id}/reabrir")
    Call<Void> reabrir(@Path("id") Long id);

    @DELETE("tareas/{id}")
    Call<Void> eliminar(@Path("id") Long id);
}
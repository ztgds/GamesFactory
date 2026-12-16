package cl.duoc.gamesfactoryfx.model; // paquete de los modelos

import cl.duoc.gamesfactoryfx.model.productos.Plataforma; // el modelo de plataforma

// El contrato de las cosas que traen una plataforma (juegos y accesorios)
public interface IPoseePlataforma {
    // Metodo para obtener/saber la plataforma del Juego/Accesorio
    Plataforma getPlataforma(); // la devuelve
}

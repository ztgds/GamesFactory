package cl.duoc.gamesfactoryfx.model;

import cl.duoc.gamesfactoryfx.model.productos.Plataforma;

// El contrato de las cosas que traen una plataforma (juegos y accesorios)
public interface IPoseePlataforma {
    // Metodo para obtener/saber la plataforma del Juego/Accesorio
    Plataforma getPlataforma(); // la devuelve
}

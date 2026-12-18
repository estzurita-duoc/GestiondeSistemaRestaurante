package cl.duoc.restaurantepicadeyoda.controller;

import cl.duoc.restaurantepicadeyoda.modelo.Menu;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class DetalleController {

    @FXML private Label lblId;
    @FXML private Label lblTipo;
    @FXML private Label lblDescripcion;
    @FXML private Label lblCantidad;
    @FXML private Label lblDetalle;
    @FXML private Label lblCosto;

    public void setMenu(Menu menu, String detalle, String costoFormateado) {
        lblId.setText(String.valueOf(menu.getId()));
        lblTipo.setText(menu.getTipo());
        lblDescripcion.setText(menu.getDescripcion());
        lblCantidad.setText(String.valueOf(menu.getCantidad()));
        lblDetalle.setText(detalle);
        lblCosto.setText(costoFormateado);
    }

    @FXML
    private void onCerrar() {
        Stage stage = (Stage) lblId.getScene().getWindow();
        stage.close();
    }
}
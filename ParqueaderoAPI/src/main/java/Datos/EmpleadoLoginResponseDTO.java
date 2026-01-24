package Datos;

public class EmpleadoLoginResponseDTO {

    private Integer idempresa;
    private String empresa;
    private String empleado;
    private String acceso;

    public EmpleadoLoginResponseDTO() {
    }

    public EmpleadoLoginResponseDTO(Integer idempresa, String empresa, String empleado, String acceso) {
        this.idempresa = idempresa;
        this.empresa = empresa;
        this.empleado = empleado;
        this.acceso = acceso;
    }

    public String getEmpresa() {
        return empresa;
    }

    public void setEmpresa(String empresa) {
        this.empresa = empresa;
    }

    public String getEmpleado() {
        return empleado;
    }

    public void setEmpleado(String empleado) {
        this.empleado = empleado;
    }

    public String getAcceso() {
        return acceso;
    }

    public void setAcceso(String acceso) {
        this.acceso = acceso;
    }

    public Integer getIdempresa() {
        return idempresa;
    }

    public void setIdempresa(Integer idempresa) {
        this.idempresa = idempresa;
    }

}

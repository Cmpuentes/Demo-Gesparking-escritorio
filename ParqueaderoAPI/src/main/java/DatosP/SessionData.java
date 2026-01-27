package DatosP;

public class SessionData {

    private String token;
    private String nombreCompleto;
    private String fechaInicio;
    private String turno;
    private int numeroTurno;
    private int idEmpresa; // 👈 NUEVO
    private String nombreEmpresa;
    private boolean turnoFinalizado;

    public SessionData() {
    }

    public SessionData(String token, String nombreCompleto, String fechaInicio, String turno, int numeroTurno, int idEmpresa, String nombreEmpresa, boolean turnoFinalizado) {
        this.token = token;
        this.nombreCompleto = nombreCompleto;
        this.fechaInicio = fechaInicio;
        this.turno = turno;
        this.numeroTurno = numeroTurno;
        this.idEmpresa = idEmpresa;
        this.nombreEmpresa = nombreEmpresa;
        this.turnoFinalizado = turnoFinalizado;
    }


    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getFechaInicio() {
        return fechaInicio;
    }

    public void setFechaInicio(String fechaInicio) {
        this.fechaInicio = fechaInicio;
    }

    public String getTurno() {
        return turno;
    }

    public void setTurno(String turno) {
        this.turno = turno;
    }

    public int getIdEmpresa() {
        return idEmpresa;
    }

    public void setIdEmpresa(int idEmpresa) {
        this.idEmpresa = idEmpresa;
    }

    public int getNumeroTurno() {
        return numeroTurno;
    }

    public void setNumeroTurno(int numeroTurno) {
        this.numeroTurno = numeroTurno;
    }

    public String getNombreEmpresa() {
        return nombreEmpresa;
    }

    public void setNombreEmpresa(String nombreEmpresa) {
        this.nombreEmpresa = nombreEmpresa;
    }

    public boolean isTurnoFinalizado() {
        return turnoFinalizado;
    }

    public void setTurnoFinalizado(boolean turnoFinalizado) {
        this.turnoFinalizado = turnoFinalizado;
    }

}

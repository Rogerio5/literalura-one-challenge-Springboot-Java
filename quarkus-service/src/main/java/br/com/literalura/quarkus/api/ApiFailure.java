package br.com.literalura.quarkus.api;
public final class ApiFailure extends RuntimeException {
    public final int status;
    public final String error;
    public ApiFailure(int status,String error,String message) { super(message); this.status=status; this.error=error; }
    public static ApiFailure missing(String resource) { return new ApiFailure(404,"Recurso nao encontrado",resource+" nao encontrado"); }
    public static ApiFailure conflict() { return new ApiFailure(409,"Conflito de integridade","Autor possui livros vinculados"); }
    public static long id(String value) {
        try { long id=Long.parseLong(value); if(id>0) return id; } catch(NumberFormatException ignored) {}
        throw new ApiFailure(400,"Parametro invalido","O parametro informado possui formato invalido");
    }
}

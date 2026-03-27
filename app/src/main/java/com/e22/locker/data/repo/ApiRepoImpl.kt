package com.e22.locker.data.repo

/*class ApiRepoImpl @Inject constructor(private val httpClient: HttpClient, private val context : Context) : ApiRepo {
    private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")


    override suspend fun fetchData(token : String): CheckResponse {
        var genericResponse : CheckResponse = CheckResponse(0)
        try {
            val response : HttpResponse = httpClient.get("${ApiRoute.Api.baseUrl}${ApiRoute.Api.route}"){
                bearerAuth(token)
            }
            if (response.status == HttpStatusCode.OK) {
                println(response.bodyAsText(Charsets.UTF_8))
                genericResponse = Json.decodeFromJsonElement(
                    CheckResponse.serializer(),
                    Json.parseToJsonElement(response.bodyAsText(Charsets.UTF_8))
                )
            }
        } catch (ex : RedirectResponseException) {
            println("Error de redireccionamiento: ${ex.response.status.description}")
        } catch (ex : ClientRequestException) {
            println("Error de configuracion del cliente: ${ex.response.status.description}")
        } catch (ex : ServerResponseException) {
            println("Error de respuesta del server: ${ex.response.status.description}")
        } catch ( ex : ConnectTimeoutException) {
            println("Error de conexión: ${ex.message}")
        } catch (ex : NoTransformationFoundException) {
            println("Error de casteo: ${ex.message}")
        } catch (ex : java.net.SocketException) {
            println("Error conexión: ${ex.message}")
        }
        return genericResponse
    }
}*/

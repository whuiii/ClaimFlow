$baseUrl = "http://localhost:8080"

function Invoke-ClaimFlow {

    param(
        [string]$Email,
        [string]$Path,
        [string]$Method = "GET",
        [hashtable]$Body,
        [string]$IdempotencyKey
    )

    $credentials = "${Email}:Demo1234!"

    $encoded = [Convert]::ToBase64String(
        [Text.Encoding]::UTF8.GetBytes($credentials)
    )

    $requestHeaders = @{
        Authorization = "Basic $encoded"
    }

    if ($Method -eq "GET") {

        return Invoke-RestMethod `
            -Uri "$baseUrl$Path" `
            -Method Get `
            -Headers $requestHeaders `
            -ErrorAction Stop
    }

    $csrf = Invoke-RestMethod `
        -Uri "$baseUrl/api/auth/csrf" `
        -Headers $requestHeaders `
        -SessionVariable webSession `
        -ErrorAction Stop

    $requestHeaders[$csrf.headerName] = $csrf.token

    if ($IdempotencyKey) {
        $requestHeaders["Idempotency-Key"] = $IdempotencyKey
    }

    $parameters = @{
        Uri = "$baseUrl$Path"
        Method = $Method
        Headers = $requestHeaders
        WebSession = $webSession
        ContentType = "application/json"
        ErrorAction = "Stop"
    }

    if ($null -ne $Body) {
        $parameters["Body"] = (
            $Body | ConvertTo-Json -Depth 5
        )
    }

    Invoke-RestMethod @parameters
}

$alice = "alice@claimflow.test"
$bob = "bob@claimflow.test"
$officerMY = "officer1@claimflow.test"
$officerSG = "officer2@claimflow.test"
$officerMY2 = "officer3@claimflow.test"
$manager = "manager@claimflow.test"
# Create base directories
$basePath = "app\src\main\java\rw\ac\auca\finalprojectgroupfa"

# Create main package directories
$directories = @(
    "base",
    "di",
    "ui\auth",
    "ui\patient",
    "ui\doctor",
    "ui\admin",
    "data\local\dao",
    "data\local\db",
    "data\remote\api",
    "data\remote\fhir",
    "data\model",
    "data\repository",
    "domain\repository",
    "domain\usecase",
    "domain\model",
    "utils\constants",
    "utils\extensions"
)

foreach ($dir in $directories) {
    $fullPath = Join-Path -Path $basePath -ChildPath $dir
    if (-not (Test-Path -Path $fullPath)) {
        New-Item -ItemType Directory -Path $fullPath -Force | Out-Null
        Write-Host "Created directory: $fullPath"
    } else {
        Write-Host "Directory already exists: $fullPath"
    }
}

Write-Host "Directory structure created successfully!"

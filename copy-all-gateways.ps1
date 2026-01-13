# Script to copy all gateway source files to unified gateway with package name updates

$ErrorActionPreference = "Stop"

# Gateway list
$gateways = @(
    "academic-sessions-gateway",
    "association-gateway",
    "buildings-gateway",
    "component-gateway",
    "courses-gateway",
    "education-specification-gateway",
    "group-gateway",
    "news-gateway",
    "offering-gateway",
    "organizations-gateway",
    "person-gateway",
    "program-gateway",
    "rooms-gateway"
)

$basePath = "d:\LV\OOAPI\Bao_Cao\Tien_do_Tuan\Tuan_4\Main_Gateway_OOAPI"
$targetBase = "d:\LV\OOAPI\Bao_Cao\Tien_do_Tuan\Tuan_4\Main_Gateway_OOAPI\unified-ooapi-gateway\src\main\java\vn\edu\ctu\unified_ooapi_gateway"

$totalFiles = 0
$copiedFiles = 0

Write-Host "=== Starting Gateway Migration ===" -ForegroundColor Cyan
Write-Host "Target: $targetBase`n" -ForegroundColor Yellow

foreach ($gateway in $gateways) {
    Write-Host "Processing: $gateway" -ForegroundColor Green
    
    # Determine source path (different gateways have different package structures)
    $sourcePath = Join-Path $basePath "$gateway\src\main\java"
    
    if (-not (Test-Path $sourcePath)) {
        Write-Host "  ⚠️  Source not found: $sourcePath" -ForegroundColor Red
        continue
    }
    
    # Find all Java files
    $javaFiles = Get-ChildItem -Path $sourcePath -Filter "*.java" -Recurse
    $totalFiles += $javaFiles.Count
    Write-Host "  Found: $($javaFiles.Count) files" -ForegroundColor White
    
    # Extract module name (e.g., "academic-sessions" from "academic-sessions-gateway")
    $moduleName = $gateway -replace '-gateway$', ''
    $moduleNameClean = $moduleName -replace '-', '_'
    
    foreach ($file in $javaFiles) {
        $relativePath = $file.FullName.Substring($sourcePath.Length + 1)
        
        # Determine category from path
        $category = ""
        $fileName = $file.Name
        
        # Skip Application.java files
        if ($fileName -like "*Application.java") {
            Write-Host "  ⏭️  Skipping Application: $fileName" -ForegroundColor DarkGray
            continue
        }
        
        # Categorize based on path patterns
        if ($relativePath -match "\\controller\\") {
            $category = "controller"
        }
        elseif ($relativePath -match "\\service\\") {
            $category = "service"
        }
        elseif ($relativePath -match "\\dto\\") {
            # Preserve dto substructure (liferay/ooapi/etc)
            if ($relativePath -match "\\dto\\([^\\]+)\\") {
                $dtoSubFolder = $matches[1]
                $category = "dto\$moduleNameClean\$dtoSubFolder"
            }
            else {
                $category = "dto\$moduleNameClean"
            }
        }
        elseif ($relativePath -match "\\config\\") {
            $category = "config"
        }
        elseif ($relativePath -match "\\security\\") {
            $category = "security"
        }
        elseif ($relativePath -match "\\filter\\") {
            $category = "filter"
        }
        elseif ($relativePath -match "\\exception\\") {
            $category = "exception"
        }
        else {
            $category = "util"
        }
        
        # Build target path
        if ($category -eq "dto\$moduleNameClean\liferay" -or $category -eq "dto\$moduleNameClean\ooapi" -or 
            $category -like "dto\$moduleNameClean\*") {
            $targetDir = Join-Path $targetBase $category
        }
        elseif ($category -in @("controller", "service", "config", "security", "filter", "exception", "util")) {
            $targetDir = Join-Path $targetBase "$category\$moduleNameClean"
        }
        else {
            $targetDir = Join-Path $targetBase $category
        }
        
        # Create target directory
        if (-not (Test-Path $targetDir)) {
            New-Item -ItemType Directory -Path $targetDir -Force | Out-Null
        }
        
        $targetFile = Join-Path $targetDir $fileName
        
        # Read source content
        $content = Get-Content -Path $file.FullName -Raw -Encoding UTF8
        
        # Update package declarations
        # Match various package patterns and update them
        $content = $content -replace 'package\s+ctu\.edu\.vn\.[^;]+;', "package vn.edu.ctu.unified_ooapi_gateway.$($category.Replace('\', '.'));"
        $content = $content -replace 'package\s+vn\.edu\.ctu\.[^;]+;', "package vn.edu.ctu.unified_ooapi_gateway.$($category.Replace('\', '.'));"
        
        # Update imports
        $content = $content -replace 'import\s+ctu\.edu\.vn\.[^;]+\.controller\.', "import vn.edu.ctu.unified_ooapi_gateway.controller.$moduleNameClean."
        $content = $content -replace 'import\s+ctu\.edu\.vn\.[^;]+\.service\.', "import vn.edu.ctu.unified_ooapi_gateway.service.$moduleNameClean."
        $content = $content -replace 'import\s+ctu\.edu\.vn\.[^;]+\.dto\.', "import vn.edu.ctu.unified_ooapi_gateway.dto.$moduleNameClean."
        $content = $content -replace 'import\s+ctu\.edu\.vn\.[^;]+\.config\.', "import vn.edu.ctu.unified_ooapi_gateway.config.$moduleNameClean."
        
        $content = $content -replace 'import\s+vn\.edu\.ctu\.[^;]+\.controller\.', "import vn.edu.ctu.unified_ooapi_gateway.controller.$moduleNameClean."
        $content = $content -replace 'import\s+vn\.edu\.ctu\.[^;]+\.service\.', "import vn.edu.ctu.unified_ooapi_gateway.service.$moduleNameClean."
        $content = $content -replace 'import\s+vn\.edu\.ctu\.[^;]+\.dto\.', "import vn.edu.ctu.unified_ooapi_gateway.dto.$moduleNameClean."
        $content = $content -replace 'import\s+vn\.edu\.ctu\.[^;]+\.config\.', "import vn.edu.ctu.unified_ooapi_gateway.config.$moduleNameClean."
        $content = $content -replace 'import\s+vn\.edu\.ctu\.[^;]+\.security\.', "import vn.edu.ctu.unified_ooapi_gateway.security.$moduleNameClean."
        $content = $content -replace 'import\s+vn\.edu\.ctu\.[^;]+\.filter\.', "import vn.edu.ctu.unified_ooapi_gateway.filter.$moduleNameClean."
        $content = $content -replace 'import\s+vn\.edu\.ctu\.[^;]+\.exception\.', "import vn.edu.ctu.unified_ooapi_gateway.exception.$moduleNameClean."
        
        # Write to target
        $content | Out-File -FilePath $targetFile -Encoding UTF8 -NoNewline
        
        $copiedFiles++
        Write-Host "  ✅ $fileName → $category" -ForegroundColor Gray
    }
    
    Write-Host ""
}

Write-Host "=== Migration Complete ===" -ForegroundColor Cyan
Write-Host "Total files found: $totalFiles" -ForegroundColor White
Write-Host "Files copied: $copiedFiles" -ForegroundColor Green
Write-Host "Files skipped: $($totalFiles - $copiedFiles)" -ForegroundColor Yellow

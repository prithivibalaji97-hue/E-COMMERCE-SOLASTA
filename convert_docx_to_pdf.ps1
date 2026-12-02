param(
    [Parameter(Mandatory=$true)]
    [string]$docxPath,
    [Parameter(Mandatory=$true)]
    [string]$pdfPath
)

$word = New-Object -ComObject Word.Application
$word.Visible = $false
try {
    $fullDocx = [System.IO.Path]::GetFullPath($docxPath)
    $fullPdf = [System.IO.Path]::GetFullPath($pdfPath)
    $doc = $word.Documents.Open($fullDocx)
    # 17 = wdFormatPDF
    $doc.SaveAs([ref]$fullPdf, [ref]17)
    $doc.Close([ref]$false)
    Write-Host "SUCCESS: PDF generated at $fullPdf"
} catch {
    Write-Error "Failed to convert DOCX to PDF: $_"
} finally {
    $word.Quit()
}

# Disable every package in a list for user 0. Nothing is uninstalled; restore.ps1 undoes it.
# Usage (Windows, with Android platform-tools): .\disable.ps1 -TvHost <tv ip> [-List debloat.txt] [-Adb adb]
param([Parameter(Mandatory=$true)][string]$TvHost, [string]$List = "debloat.txt", [string]$Adb = "adb")
if ($TvHost -notmatch ':') { $TvHost = "$($TvHost):5555" }
& $Adb connect $TvHost | Out-Null
Get-Content $List | ForEach-Object { ($_ -replace '#.*', '').Trim() } | Where-Object { $_ -match '^[A-Za-z0-9_.]+$' } | ForEach-Object {
  $out = & $Adb -s $TvHost shell pm disable-user --user 0 $_ 2>&1 | Select-Object -Last 1
  "{0,-46} {1}" -f $_, $out
}

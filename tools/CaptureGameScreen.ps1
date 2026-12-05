Add-Type -AssemblyName System.Drawing
Add-Type -AssemblyName System.Windows.Forms

$game = Get-Process java, javaw -ErrorAction SilentlyContinue |
    Where-Object { $_.MainWindowTitle -like 'Minecraft*' } |
    Select-Object -First 1
if ($null -eq $game) {
    throw 'Minecraft window was not found.'
}

Add-Type @'
using System;
using System.Runtime.InteropServices;
public static class GameWindowCapture {
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr handle);
    [DllImport("user32.dll")] public static extern void keybd_event(byte key, byte scan, uint flags, UIntPtr extra);
}
'@

[GameWindowCapture]::SetForegroundWindow($game.MainWindowHandle) | Out-Null
Start-Sleep -Milliseconds 500
# Toggle fullscreen for a clean, game-only showcase capture.
[GameWindowCapture]::keybd_event(0x7A, 0, 0, [UIntPtr]::Zero) # F11 down
[GameWindowCapture]::keybd_event(0x7A, 0, 2, [UIntPtr]::Zero) # F11 up
Start-Sleep -Seconds 2

$bounds = [System.Windows.Forms.Screen]::PrimaryScreen.Bounds
$bitmap = New-Object System.Drawing.Bitmap($bounds.Width, $bounds.Height)
$graphics = [System.Drawing.Graphics]::FromImage($bitmap)
$graphics.CopyFromScreen($bounds.Location, [System.Drawing.Point]::Empty, $bounds.Size)
$imageFolder = Get-ChildItem -Directory | Where-Object {
    (Get-ChildItem -LiteralPath $_.FullName -Filter '*.mp4' -ErrorAction SilentlyContinue |
        Measure-Object).Count -gt 0
} | Select-Object -First 1
if ($null -eq $imageFolder) {
    throw 'Project image folder was not found.'
}
$bitmap.Save((Join-Path $imageFolder.FullName 'AgeFruits_InGame_Showcase.png'),
    [System.Drawing.Imaging.ImageFormat]::Png)
$graphics.Dispose()
$bitmap.Dispose()

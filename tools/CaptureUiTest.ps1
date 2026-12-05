Add-Type -AssemblyName System.Drawing
Add-Type -AssemblyName System.Windows.Forms
Add-Type @'
using System;
using System.Runtime.InteropServices;
public static class GameWindowCapture {
    [DllImport("user32.dll")] public static extern bool SetForegroundWindow(IntPtr handle);
    [DllImport("user32.dll")] public static extern bool ShowWindow(IntPtr handle, int command);
    [DllImport("user32.dll")] public static extern bool GetWindowRect(IntPtr handle, out RECT rect);
    [DllImport("user32.dll")] public static extern bool SetCursorPos(int x, int y);
    [DllImport("user32.dll")] public static extern void mouse_event(uint flags, uint dx, uint dy, uint data, UIntPtr extra);
    [DllImport("user32.dll")] public static extern void keybd_event(byte key, byte scan, uint flags, UIntPtr extra);
}
[StructLayout(LayoutKind.Sequential)] public struct RECT {
    public int Left, Top, Right, Bottom;
}
'@

$game = Get-Process java, javaw -ErrorAction SilentlyContinue |
    Where-Object { $_.MainWindowTitle -like 'Minecraft*' } |
    Select-Object -First 1
if ($null -eq $game) {
    throw 'Minecraft window was not found.'
}
Write-Output "Minecraft process id=$($game.Id); title=$($game.MainWindowTitle); handle=$($game.MainWindowHandle)"

$shell = New-Object -ComObject WScript.Shell
[void]$shell.AppActivate($game.Id)
[System.Windows.Forms.SendKeys]::SendWait('%{TAB}')
[void][GameWindowCapture]::ShowWindow($game.MainWindowHandle, 9)
[void][GameWindowCapture]::SetForegroundWindow($game.MainWindowHandle)
[RECT]$rect = New-Object RECT
[void][GameWindowCapture]::GetWindowRect($game.MainWindowHandle, [ref]$rect)
[GameWindowCapture]::keybd_event(0x1B, 0, 0, [UIntPtr]::Zero)
[GameWindowCapture]::keybd_event(0x1B, 0, 2, [UIntPtr]::Zero)
Start-Sleep -Milliseconds 800
[GameWindowCapture]::keybd_event(0x48, 0, 0, [UIntPtr]::Zero)
[GameWindowCapture]::keybd_event(0x48, 0, 2, [UIntPtr]::Zero)
Start-Sleep -Seconds 2
$bounds = [System.Windows.Forms.Screen]::PrimaryScreen.Bounds
$bitmap = New-Object System.Drawing.Bitmap($bounds.Width, $bounds.Height)
$graphics = [System.Drawing.Graphics]::FromImage($bitmap)
$graphics.CopyFromScreen($bounds.Location, [System.Drawing.Point]::Empty, $bounds.Size)
$bitmap.Save((Join-Path (Get-Location) 'build/Cultivation_UI_Test_HUD.png'),
    [System.Drawing.Imaging.ImageFormat]::Png)
$graphics.Dispose()
$bitmap.Dispose()

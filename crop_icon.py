from PIL import Image
import os

path = r"d:\Antigravity\Home Assistant Dashboard App\app\src\main\res\mipmap-xxxhdpi\ic_launcher.webp"
try:
    img = Image.open(path)
    width, height = img.size
    
    # Crop 35% from each side to "zoom in" heavily
    left = width * 0.35
    top = height * 0.35
    right = width * 0.65
    bottom = height * 0.65
    
    img_cropped = img.crop((left, top, right, bottom))
    img_cropped = img_cropped.resize((width, height), Image.Resampling.LANCZOS)
    
    img_cropped.save(path, "WEBP")
    print("Successfully cropped and resized icon.")
except Exception as e:
    print(f"Error: {e}")

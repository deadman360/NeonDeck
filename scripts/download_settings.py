import urllib.request
import json
import os
import shutil

PROJECT_ID = "2363575316695911705"
API_URL = "https://stitch.googleapis.com/mcp"
CONFIG_PATH = "/home/deadman360/.gemini/antigravity/mcp_config.json"

def get_api_key():
    with open(CONFIG_PATH) as f:
        return json.load(f)["mcpServers"]["stitch"]["headers"]["X-Goog-Api-Key"]

def run():
    key = get_api_key()
    headers = {
        "Content-Type": "application/json",
        "X-Goog-Api-Key": key
    }
    payload = {
        "jsonrpc": "2.0",
        "id": 1,
        "method": "tools/call",
        "params": {
            "name": "generate_screen_from_text",
            "arguments": {
                "projectId": PROJECT_ID,
                "prompt": "Settings Screen with a minimal list layout containing: Theme option (Dark / Light / System) with a dropdown/toggle, and an About/Info section displaying App Version '1.0' and Creator credits.",
                "deviceType": "MOBILE",
                "modelId": "GEMINI_3_1_PRO"
            }
        }
    }
    print("Calling generate_screen_from_text...")
    req = urllib.request.Request(API_URL, data=json.dumps(payload).encode('utf-8'), headers=headers, method='POST')
    with urllib.request.urlopen(req) as response:
        res_data = json.loads(response.read().decode('utf-8'))
        
    text_content = res_data["result"]["content"][0]["text"]
    response_obj = json.loads(text_content)
    
    screen = response_obj["outputComponents"][0]["design"]["screens"][0]
    html_url = screen["htmlCode"]["downloadUrl"]
    png_url = screen["screenshot"]["downloadUrl"]
    
    dest_dir = "/home/deadman360/Projects/NeonDeck/screen-design/settings_screen"
    os.makedirs(dest_dir, exist_ok=True)
    
    print(f"Downloading HTML from {html_url}")
    urllib.request.urlretrieve(html_url, os.path.join(dest_dir, "code.html"))
    print(f"Downloading PNG from {png_url}")
    urllib.request.urlretrieve(png_url, os.path.join(dest_dir, "screen.png"))
    print("Downloaded successfully.")
    
    # Copy to settings subagent's worktree
    subagent_dest = "/home/deadman360/.gemini/antigravity/brain/1f9957fd-2e9a-4368-a0b2-b2fb3b597573/.system_generated/worktrees/subagent-Settings-Implementer-StitchFeatureImplementer-6e7ecaee/screen-design/settings_screen"
    os.makedirs(subagent_dest, exist_ok=True)
    shutil.copy(os.path.join(dest_dir, "code.html"), os.path.join(subagent_dest, "code.html"))
    shutil.copy(os.path.join(dest_dir, "screen.png"), os.path.join(subagent_dest, "screen.png"))
    print(f"Copied to subagent worktree: {subagent_dest}")

if __name__ == "__main__":
    run()

#!/usr/bin/env python3
import os
import json
import urllib.request
import urllib.error
import argparse
import sys
import re

API_URL = "https://stitch.googleapis.com/mcp"
PROJECT_ID = "2363575316695911705"

def get_api_key():
    config_path = "/home/deadman360/.gemini/antigravity/mcp_config.json"
    if not os.path.exists(config_path):
        key = os.environ.get("STITCH_API_KEY")
        if key:
            return key
        raise FileNotFoundError(f"Config file not found at {config_path} and STITCH_API_KEY environment variable is not set.")
    
    with open(config_path, "r") as f:
        config = json.load(f)
    try:
        return config["mcpServers"]["stitch"]["headers"]["X-Goog-Api-Key"]
    except KeyError:
        raise KeyError("Stitch API key not found in mcp_config.json structure.")

def call_mcp(method, params):
    api_key = get_api_key()
    headers = {
        "Content-Type": "application/json",
        "X-Goog-Api-Key": api_key
    }
    payload = {
        "jsonrpc": "2.0",
        "id": 1,
        "method": "tools/call",
        "params": {
            "name": method,
            "arguments": params
        }
    }
    req = urllib.request.Request(API_URL, data=json.dumps(payload).encode('utf-8'), headers=headers, method='POST')
    try:
        with urllib.request.urlopen(req) as response:
            res_data = json.loads(response.read().decode('utf-8'))
            if "error" in res_data:
                print(f"Error calling {method}: {res_data['error']}", file=sys.stderr)
                sys.exit(1)
            content = res_data.get("result", {}).get("content", [])
            if content and "text" in content[0]:
                text = content[0]["text"]
                try:
                    return json.loads(text)
                except ValueError:
                    return text
            return res_data.get("result", {})
    except urllib.error.HTTPError as e:
        print(f"HTTP Error {e.code}: {e.read().decode('utf-8')}", file=sys.stderr)
        sys.exit(1)
    except Exception as e:
        print(f"Error: {str(e)}", file=sys.stderr)
        sys.exit(1)

def list_screens():
    data = call_mcp("list_screens", {"projectId": PROJECT_ID})
    return data.get("screens", [])

def sanitize_filename(name):
    name = name.lower()
    name = re.sub(r'[^a-z0-9_]', '_', name)
    return re.sub(r'_+', '_', name).strip('_')

def download_file(url, filepath):
    print(f"Downloading {url} to {filepath}...")
    try:
        # Request with user-agent to avoid potential bot blocks
        req = urllib.request.Request(url, headers={'User-Agent': 'Mozilla/5.0'})
        with urllib.request.urlopen(req) as response:
            with open(filepath, 'wb') as f:
                f.write(response.read())
    except Exception as e:
        print(f"Failed to download {url}: {e}", file=sys.stderr)

def sync_screens(target_screen_title=None):
    screens = list_screens()
    base_dir = os.path.abspath("screen-design")
    os.makedirs(base_dir, exist_ok=True)
    
    found = False
    for screen in screens:
        title = screen.get("title")
        if target_screen_title and target_screen_title.lower() != title.lower():
            continue
            
        found = True
        folder_name = sanitize_filename(title)
        screen_dir = os.path.join(base_dir, folder_name)
        os.makedirs(screen_dir, exist_ok=True)
        
        print(f"\n--- Syncing screen: {title} in {screen_dir} ---")
        
        html_code = screen.get("htmlCode", {})
        if html_code and "downloadUrl" in html_code:
            download_file(html_code["downloadUrl"], os.path.join(screen_dir, "code.html"))
            
        screenshot = screen.get("screenshot", {})
        if screenshot and "downloadUrl" in screenshot:
            download_file(screenshot["downloadUrl"], os.path.join(screen_dir, "screen.png"))
            
    if target_screen_title and not found:
        print(f"Screen with title '{target_screen_title}' not found in project.", file=sys.stderr)
        sys.exit(1)

def generate_screen(prompt):
    print(f"Generating new screen with prompt: '{prompt}'...")
    call_mcp("generate_screen_from_text", {
        "projectId": PROJECT_ID,
        "prompt": prompt,
        "deviceType": "MOBILE",
        "modelId": "GEMINI_3_1_PRO"
    })
    print("Generation request completed. Syncing all screens...")
    sync_screens()

def edit_screen(screen_title, prompt):
    print(f"Editing screen '{screen_title}' with prompt: '{prompt}'...")
    screens = list_screens()
    screen_id = None
    for s in screens:
        if s.get("title").lower() == screen_title.lower():
            screen_id = s.get("name").split("/")[-1].strip()
            break
            
    if not screen_id:
        print(f"Screen with title '{screen_title}' not found in project. Current screens:")
        for s in screens:
            print(f" - {s.get('title')}")
        sys.exit(1)
        
    print(f"Found screen ID: {screen_id}. Calling edit_screens...")
    call_mcp("edit_screens", {
        "projectId": PROJECT_ID,
        "selectedScreenIds": [screen_id],
        "prompt": prompt,
        "deviceType": "MOBILE",
        "modelId": "GEMINI_3_1_PRO"
    })
    print("Edit request completed. Syncing screens...")
    sync_screens(screen_title)

def main():
    parser = argparse.ArgumentParser(description="Stitch MCP Design Client")
    subparsers = parser.add_subparsers(dest="command", required=True)
    
    # List command
    subparsers.add_parser("list", help="List all screens in the project")
    
    # Sync command
    sync_parser = subparsers.add_parser("sync", help="Sync screens to local screen-design/ directory")
    sync_parser.add_argument("--title", help="Optional specific screen title to sync")
    
    # Generate command
    gen_parser = subparsers.add_parser("generate", help="Generate a new screen using text prompt")
    gen_parser.add_argument("prompt", help="Text prompt describing the screen to generate")
    
    # Edit command
    edit_parser = subparsers.add_parser("edit", help="Edit an existing screen design")
    edit_parser.add_argument("title", help="Title of the screen to edit")
    edit_parser.add_argument("prompt", help="Instruction prompt for edits")
    
    args = parser.parse_args()
    
    if args.command == "list":
        screens = list_screens()
        print(f"Screens in project {PROJECT_ID}:")
        for s in screens:
            print(f"- {s.get('title')} ({s.get('name')})")
            
    elif args.command == "sync":
        sync_screens(args.title)
        
    elif args.command == "generate":
        generate_screen(args.prompt)
        
    elif args.command == "edit":
        edit_screen(args.title, args.prompt)

if __name__ == "__main__":
    main()

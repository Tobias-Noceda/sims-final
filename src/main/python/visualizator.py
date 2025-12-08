import numpy as np
import matplotlib.pyplot as plt
from matplotlib.animation import FuncAnimation
from mpl_toolkits.mplot3d import Axes3D
import re

def parse_three_body_output(filename):
    """
    Parse the three-body simulation output file.
    
    Returns:
        M: Third body mass
        timesteps: list of dicts with 'time' and 'particles' (each particle has x, y, z, vx, vy, vz)
    """
    with open(filename, 'r') as f:
        lines = f.readlines()
    
    # Parse metadata
    M = float(lines[0].strip().split('=')[1])
    
    timesteps = []
    i = 1  # Start at line 2 (index 1), which contains the first t[...]
    
    while i < len(lines):
        line = lines[i].strip()
        
        # Parse time line
        if line.startswith('t['):
            time_match = re.match(r't\[([\d.,]+)\]', line)
            time = float(time_match.group(1).replace(',', '.'))
            particles = []
            
            # Read n particles
            for j in range(2):
                i += 1
                if i >= len(lines):
                    break
                particle_line = lines[i].strip()
                values = [float(x.replace(',', '.')) for x in particle_line.split(';') if x]
                
                if len(values) >= 6:
                    particles.append({
                        'x': values[0],
                        'y': values[1],
                        'z': values[2],
                        'vx': values[3],
                        'vy': values[4],
                        'vz': values[5]
                    })
            
            timesteps.append({
                'time': time,
                'particles': particles
            })
        
        i += 1
    
    return M, timesteps


def create_three_body_animation(filename, output_file='three_body_animation.mp4', fps=30, skip_frames=1):
    """
    Create an animated visualization of the three-body simulation.
    
    Args:
        filename: path to the simulation output file
        output_file: path to save the animation
        fps: frames per second for the animation
        skip_frames: only plot every nth frame (to speed up animation)
    """
    print(f"Parsing {filename}...")
    M, timesteps = parse_three_body_output(filename)
    
    # Subsample timesteps if needed
    timesteps = timesteps[::skip_frames]
    
    # Create figure
    fig = plt.figure(figsize=(12, 10))
    ax = fig.add_subplot(111, projection='3d')
    
    # Find bounds for consistent scaling
    all_positions = []
    for ts in timesteps:
        for p in ts['particles']:
            all_positions.append([p['x'], p['y'], p['z']])
    all_positions = np.array(all_positions)
    
    x_min, x_max = all_positions[:, 0].min(), all_positions[:, 0].max()
    y_min, y_max = all_positions[:, 1].min(), all_positions[:, 1].max()
    z_min, z_max = all_positions[:, 2].min(), all_positions[:, 2].max()
    
    # Add some padding
    padding = 0.1 * max(x_max - x_min, y_max - y_min, z_max - z_min)
    x_min, x_max = x_min - padding, x_max + padding
    y_min, y_max = y_min - padding, y_max + padding
    z_min, z_max = z_min - padding, z_max + padding
    
    # Initialize scatter plots (two separate ones if galaxies mode)
    scatter = ax.scatter([], [], [], c='blue', marker='o', s=20, alpha=0.6)
    
    time_text = ax.text2D(0.05, 0.95, '', transform=ax.transAxes, fontsize=12)
    
    # Set labels and limits
    ax.set_xlabel('X')
    ax.set_ylabel('Y')
    ax.set_zlabel('Z')
    ax.set_xlim(x_min, x_max)
    ax.set_ylim(y_min, y_max)
    ax.set_zlim(z_min, z_max)
    ax.set_title(f'Three-Body Simulation')

    def init():
        """Initialize animation"""
        scatter._offsets3d = ([], [], [])
        time_text.set_text('')
        return scatter, time_text
    
    def update(frame):
        """Update animation frame"""
        ts = timesteps[frame]
        particles = ts['particles']
        
        # Extract positions
        xs = [p['x'] for p in particles]
        ys = [p['y'] for p in particles]
        zs = [p['z'] for p in particles]
        
        # Update scatter plot
        scatter._offsets3d = (xs, ys, zs)
        
        return scatter, time_text
    
    # Create animation
    print("Creating animation...")
    anim = FuncAnimation(fig, update, init_func=init, frames=len(timesteps), 
                        interval=1000/fps, blit=False, repeat=True)
    
    # Save animation
    print(f"Saving animation to {output_file}...")
    try:
        anim.save(output_file, writer='ffmpeg', fps=fps, dpi=100)
        print(f"Animation saved successfully!")
    except Exception as e:
        print(f"Error saving animation: {e}")
        print("Trying to save as GIF instead...")
        output_file = output_file.replace('.mp4', '.gif')
        anim.save(output_file, writer='pillow', fps=fps)
        print(f"Animation saved as GIF: {output_file}")
    
    plt.show()


def create_2d_projection_animation(filename, output_file='three_body_animation_2d.mp4', 
                                   fps=30, skip_frames=1, projection='xy'):
    """
    Create a 2D projection animation of the three-body simulation.
    
    Args:
        filename: path to the simulation output file
        output_file: path to save the animation
        fps: frames per second for the animation
        skip_frames: only plot every nth frame
        projection: 'xy', 'xz', or 'yz' for which plane to project onto
    """
    print(f"Parsing {filename}...")
    M, timesteps = parse_three_body_output(filename)
    
    # Subsample timesteps if needed
    timesteps = timesteps[::skip_frames]
    
    # Create figure
    fig, ax = plt.subplots(figsize=(10, 10))
    
    # Find bounds
    all_positions = []
    for ts in timesteps:
        for p in ts['particles']:
            all_positions.append([p['x'], p['y'], p['z']])
    all_positions = np.array(all_positions)
    
    # Select projection
    if projection == 'xy':
        idx1, idx2 = 0, 1
        xlabel, ylabel = 'X', 'Y'
    elif projection == 'xz':
        idx1, idx2 = 0, 2
        xlabel, ylabel = 'X', 'Z'
    else:  # 'yz'
        idx1, idx2 = 1, 2
        xlabel, ylabel = 'Y', 'Z'
    
    min1, max1 = all_positions[:, idx1].min(), all_positions[:, idx1].max()
    min2, max2 = all_positions[:, idx2].min(), all_positions[:, idx2].max()
    
    # Add padding
    padding = 0.1 * max(max1 - min1, max2 - min2)
    
    # Initialize scatter plots (two separate ones if galaxies mode)
    scatter = ax.scatter([], [], c='blue', marker='o', s=30, alpha=0.7)
    
    time_text = ax.text(0.05, 0.95, '', transform=ax.transAxes, 
                       fontsize=12, verticalalignment='top')
    
    ax.set_xlabel(xlabel)
    ax.set_ylabel(ylabel)
    ax.set_xlim(min1 - padding, max1 + padding)
    ax.set_ylim(min2 - padding, max2 + padding)
    ax.set_aspect('equal')
    ax.grid(True, alpha=0.3)
    ax.set_title(f'Three-Body Simulation Projection: {projection.upper()}')
    
    def init():
        scatter.set_offsets(np.empty((0, 2)))
        time_text.set_text('')
        return scatter, time_text
    
    def update(frame):
        ts = timesteps[frame]
        particles = ts['particles']

        # Extract positions based on projection
        if projection == 'xy':
            pos = [[p['x'], p['y']] for p in particles]
        elif projection == 'xz':
            pos = [[p['x'], p['z']] for p in particles]
        else:  # 'yz'
            pos = [[p['y'], p['z']] for p in particles]
        
        scatter.set_offsets(pos)
        time_text.set_text(f'Time: {ts["time"]:.6f} s\nFrame: {frame}/{len(timesteps)-1}')
        
        return scatter, time_text
    
    # Create animation
    print("Creating animation...")
    anim = FuncAnimation(fig, update, init_func=init, frames=len(timesteps),
                        interval=1000/fps, blit=False, repeat=True)
    
    # Save animation
    print(f"Saving animation to {output_file}...")
    try:
        anim.save(output_file, writer='ffmpeg', fps=fps, dpi=100)
        print(f"Animation saved successfully!")
    except Exception as e:
        print(f"Error saving animation: {e}")
        print("Trying to save as GIF instead...")
        output_file = output_file.replace('.mp4', '.gif')
        anim.save(output_file, writer='pillow', fps=fps)
        print(f"Animation saved as GIF: {output_file}")
    
    plt.show()


if __name__ == "__main__":
    import sys
    
    # Default parameters
    input_file = "out/output.txt"
    skip_frames = 2  # Only plot every 2 frame for faster animation
    fps = 50
    animation_type = '3d'  # '3d', 'xy', 'xz', or 'yz'
    
    # Parse command line arguments
    if len(sys.argv) > 1:
        input_file = sys.argv[1]
    if len(sys.argv) > 2:
        skip_frames = int(sys.argv[2])
    if len(sys.argv) > 3:
        fps = int(sys.argv[3])
    if len(sys.argv) > 4:
        animation_type = sys.argv[4]
    
    print(f"Input file: {input_file}")
    print(f"Skip frames: {skip_frames}")
    print(f"FPS: {fps}")
    print(f"Animation type: {animation_type}")
    
    if animation_type == '3d':
        create_three_body_animation(input_file, 'three_body_animation_3d.mp4', fps, skip_frames)
    elif animation_type in ['xy', 'xz', 'yz']:
        create_2d_projection_animation(input_file, f'three_body_animation_{animation_type}.mp4', 
                                      fps, skip_frames, animation_type)
    else:
        print(f"Unknown animation type: {animation_type}")
        print("Valid options: 3d, xy, xz, yz")
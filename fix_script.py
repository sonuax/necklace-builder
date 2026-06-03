import re

with open('src/main/java/gui/MainApp.java', 'r') as f:
    lines = f.readlines()

out = []
skip = False
for i, line in enumerate(lines):
    if "Button moveLeft = new Button(\"←\"); moveLeft.getStyleClass().add(\"item-move-btn\");" in line and i < 1350:
        skip = True
    if skip and "} else {" in line and "necklacePane.getChildren().add(gemView);" in lines[i+1]:
        skip = False
        out.append(line)
        continue
    if not skip:
        out.append(line)

with open('src/main/java/gui/MainApp.java', 'w') as f:
    f.writelines(out)

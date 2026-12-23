# DSA Group Project - Prefix Autocomplete System
## 1. Build and run 
1. Command Line: go to project root folder then run
```
mvn clean javafx:run
```

2. If using VSCode: press `Ctrl` + `Shift` + `P` then find and choose `Java: Configure Java Runtime` -> choose **JavaSE 25** or later version then `Apply Settings`
3. When running, if it ask for select Package to start -> choose `App.java`.  
    ![alt text](readme.png)

## 2. Git and GitHub contribution tutorial (for members)

- Install Git: <https://git-scm.com/>
- In VS Code, sign in to GitHub (account that already a collaborator of this repository).
- Open the **Source Control** tab (branch/tree icon).
- Click `Clone Repository`, choose `Clone from Github` then `dsa_final_dictionary`, then choose a folder to save the project.
- Remember that folder, it is your project working place.
- Next time you going to code, open the folder `dsa_final_dictionary` in this folder in VS Code.
- Git quick cmd guide: <https://github.com/git-guides>, or use GUI tutorial below

### Git Configuration - For contribution to be record

Before You use git, enter command in terminal (replace with your github username and github email -> go github settings and find your email, if you enabled `Keep my email private` - use your unique GitHub no-reply address, it looks like ID+username@users.noreply.github.com):

```
git config --global user.name "Your Name"
```
```
git config --global user.email "your.email@example.com"
```


### Commit and Push in VS Code (GUI)
**Remember** to always **pull** before code.

1. After editing files, open **Source Control**.
2. Click `+` next to each file you want to save the change to the server.
3. Enter a commit message( what you just code or do).
4. Click the dropdown button `v` near **Commit**, then choose **Commit & Push**.
5. To get latest changes from teammates, click the three dot `...` near the repository title **dsa_final_dictionary** in Source control tab then pull.

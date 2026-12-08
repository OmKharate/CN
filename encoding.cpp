#include <iostream>
using namespace std;

void unipolarNRZ(int arr[], int n)
{
    cout << "Encoded Signal: ";
    for(int i=0;i<n;i++)
    {
        if(arr[i]==1)
            cout<<"- ";
        else
            cout<<"_ ";
    }
    cout<<endl;
}

void polarNRZL(int arr[], int n)
{
    cout << "Encoded Signal: ";
    for(int i=0;i<n;i++)
    {
        if(arr[i]==1)
            cout<<"_ ";
        else
            cout<<"- ";
    }
    cout<<endl;
}

void polarNRZI(int arr[], int n)
{
    char level = '-';   // Start at +V

    cout << "Encoded Signal: ";

    for(int i=0;i<n;i++)
    {
        if(arr[i]==1)   // Toggle on 1
        {
            if(level=='-')
                level='_';
            else
                level='-';
        }

        cout << level << " ";
    }

    cout << endl;
}

void RZ(int arr[], int n)
{
    cout<<"Encoded Signal: ";

    for(int i=0;i<n;i++)
    {
        if(arr[i]==1)
            cout<<"-|_";
        else
            cout<<"_|-";
    }

    cout<<endl;
}

void Manchester(int arr[], int n)
{
    cout<<"Encoded Signal: ";

    for(int i=0;i<n;i++)
    {
        if(arr[i]==1)
            cout<<"_|- ";
        else
            cout<<"-|_ ";
    }

    cout<<endl;
}

void DifferentialManchester(int arr[], int n)
{
    char level = '-';      // Starting level

    cout << "Encoded Signal: ";

    for(int i = 0; i < n; i++)
    {
        if(arr[i] == 1)
        {   
            if(level == '-')
                cout << "-|_ ";
            else
                cout << "_|- ";
        }
        else
        {
            if(level == '-')
                cout << "|_|- ";
            else
                cout << "|-|_ ";
            level = (level == '-') ? '_' : '-';
        }
        level = (level == '-') ? '_' : '-';
    }

    cout << endl;
}

int main()
{
    int n;

    cout<<"Enter number of bits: ";
    cin>>n;

    int arr[n];

    cout<<"Enter bits (0 or 1): ";
    for(int i=0;i<n;i++)
        cin>>arr[i];

    int choice;

    do
    {
        cout<<"\n========== LINE ENCODING ==========\n";
        cout<<"1. Unipolar NRZ\n";
        cout<<"2. Polar NRZ-I\n";
        cout<<"3. Polar NRZ-L\n";
        cout<<"4. Polar RZ\n";
        cout<<"5. Manchester\n";
        cout<<"6. Differential Manchester\n";
        cout<<"0. Exit\n";

        cout<<"Enter your choice: ";
        cin>>choice;

        switch(choice)
        {
            case 1:
                unipolarNRZ(arr,n);
                break;

            case 2:
                polarNRZI(arr,n);
                break;

            case 3:
                polarNRZL(arr,n);
                break;

            case 4:
                RZ(arr,n);
                break;

            case 5:
                Manchester(arr,n);
                break;

            case 6:
                DifferentialManchester(arr,n);
                break;

            case 0:
                cout<<"Program Ended.\n";
                break;

            default:
                cout<<"Invalid Choice!\n";
        }

    }while(choice!=0);

    return 0;
}
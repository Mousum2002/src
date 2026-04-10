package deco;

public class Showfee implements HealthServiceDeco
{

	@Override
	public String getDescription()
	{
		String baseDes = "[ Visit fee ]  " + getCost();
		return baseDes;
	}

	@Override
	public double getCost()
	{ return 10; }

}
